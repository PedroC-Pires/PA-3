# Backend - API de Estoque de Pastilhas

API Spring Boot 3.5/Java 21 para o estoque de pastilhas da DDA Metalúrgica. Contrato da API em `docs/openapi.yaml`. Documentos de contexto em `docs/context/`.

## Requisitos

- JDK 21
- Maven Wrapper incluído (`mvnw` e `mvnw.cmd`). Não precisa ter Maven instalado
- PostgreSQL apenas em `prod`. Nos perfis `dev` e `test`, usa H2 em memória

## Rodar

### Dev

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux:

```bash
./mvnw spring-boot:run
```

O perfil padrão é `dev`. A API fica em `http://localhost:8080/api/v1`, usa H2 em memória e cria o gerente inicial. O banco é recriado a cada execução.

Swagger só liga no perfil `dev`:

- `http://localhost:8080/api/v1/swagger-ui.html`
- `http://localhost:8080/api/v1/actuator/health`

Em `test` e `prod`, `api-docs` e `swagger-ui` ficam desligados.

Login inicial:

```text
email: gerente@dda.com.br
senha: gerente123
```

### Testes

```powershell
.\mvnw.cmd test
```

Ou no Linux:

```bash
./mvnw test
```

Os testes cobrem Security, JWT, Flyway, RBAC, validação, saldo e formato de erro.

### Produção

```powershell
.\mvnw.cmd clean package
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = "jdbc:postgresql://host:5432/dda_estoque"
$env:DB_USER = "dda_estoque"
$env:DB_PASSWORD = "senha-forte"
$env:JWT_SECRET = "base64-de-ao-menos-32-bytes"
$env:CORS_ALLOWED_ORIGINS = "https://app.dda.example"
java -jar target/estoque-api-1.0.0.jar
```

Em `prod`, TLS liga por padrão. Passe um keystore PKCS12 em `SSL_KEYSTORE` e `SSL_KEYSTORE_PASSWORD`. Se a TLS terminar no proxy ou gateway, use `SSL_ENABLED=false` nesse componente e mantenha a URL pública em HTTPS.

## Configuração

| Variável | Padrão | Uso |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` | `dev`, `test` ou `prod` |
| `DB_URL`, `DB_USER`, `DB_PASSWORD`, `DB_DRIVER` | H2 em memória | Datasource. Em `prod`, use PostgreSQL |
| `JWT_SECRET` | valor só para dev | Base64 com >= 32 bytes, HS256 |
| `JWT_EXPIRATION_SECONDS` | `900` | Validade do token em segundos |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Origens separadas por vírgula. `*` é rejeitado na subida |
| `BOOTSTRAP_GERENTE_NOME` | `Administrador` | Nome do gerente criado no primeiro boot |
| `BOOTSTRAP_GERENTE_EMAIL` | `gerente@dda.com.br` | E-mail do gerente inicial |
| `BOOTSTRAP_GERENTE_SENHA` | `gerente123` | Senha do gerente inicial. Troque fora do dev |
| `LOGIN_MAX_ATTEMPTS` | `5` | Tentativas de login por janela e origem |
| `LOGIN_WINDOW_SECONDS` | `900` | Janela do limitador de login em segundos |
| `SSL_ENABLED` | `true` em `prod` | TLS no Spring. Use `false` quando o proxy termina a TLS |
| `SSL_KEYSTORE`, `SSL_KEYSTORE_PASSWORD`, `SSL_KEYSTORE_TYPE`, `SSL_KEY_ALIAS` | vazios | Keystore usado com `SSL_ENABLED=true` |

No perfil `prod`, a aplicação não sobe se `JWT_SECRET` ou `BOOTSTRAP_GERENTE_SENHA` estiverem ausentes ou com os valores de desenvolvimento.

O front-end chama `/api/v1` por padrão e o Vite encaminha `/api` para a porta 8080.

## Auth

Não existe cadastro público. Contas são criadas por `POST /usuarios`, só para `GERENTE`.

`POST /auth/login` é público e tem limite de tentativas. A resposta é:

```json
{
  "token": "...",
  "tipo": "Bearer",
  "expiraEm": 900,
  "usuario": {}
}
```

`expiraEm` está em segundos. O token é JWT HS256 enviado como `Authorization: Bearer <token>`. No front-end, ele fica só em memória.

Não há sessão nem cookie. O CORS usa `allowCredentials=false` e o CSRF está desligado porque a API é bearer e stateless.

Senhas são salvas com BCrypt e nunca voltam na resposta.

Erros usam sempre `ErroResponse`:

```json
{
  "timestamp": "...",
  "status": 422,
  "erro": "SaldoInsuficiente",
  "mensagem": "...",
  "validacoes": []
}
```

Stack trace não é devolvido ao cliente.

## Permissões

| Recurso | `OPERADOR` | `GERENTE` |
| --- | --- | --- |
| Login | Sim | Sim |
| Consultar pastilhas, saldos, fabricantes e fornecedores | Sim | Sim |
| Registrar `ENTRADA` e `SAIDA` | Sim | Sim |
| Registrar `AJUSTE` | Não | Sim |
| Consultar movimentações e histórico | Sim | Sim |
| Consultar alertas e relatórios | Não | Sim |
| Catálogo, estoque mínimo e cadastros | Não | Sim |
| Usuários | Não | Sim |
| Auditoria, somente leitura | Não | Sim |

Histórico e auditoria não têm rota de edição ou exclusão.

## Paginação

- Em uma listagem, `page`, `size`, `sort` ou `direcao` habilitam o envelope
  `{ conteudo, pagina, tamanho, totalElementos, totalPaginas, ultima }`.
- Sem esses parâmetros, a resposta permanece como array simples, por compatibilidade.
- `size` aceita de `1` a `100`; `page` começa em `0`; `direcao` aceita `ASC` ou `DESC`.
- `sort` é validado por whitelist. Campos comuns: `id`, `codigo`, `descricao`, `nome`, `dataHora`, `tipo`, `quantidade`.
- Tokens são revalidados contra a tabela `usuarios` a cada requisição: exclusão ou inativação do usuário invalida o token imediatamente.

## Regras da API

- Saldo e movimentação são gravados na mesma transação, com `SELECT ... FOR UPDATE` via JPQL.
- `SAIDA` e `AJUSTE` com `DEBITO` acima do saldo retornam `422` com `SaldoInsuficiente`.
- `AJUSTE` exige `motivo`, `motivoAjuste` e `sentido` (`CREDITO` ou `DEBITO`).
- `ENTRADA` pode enviar `fornecedorId`. Os outros tipos não podem.
- Código de pastilha, CNPJ de fabricante/fornecedor e e-mail de usuário são únicos. Duplicata retorna `409`.
- Exclusão de catálogo é lógica (`ativo=false`) para manter o histórico.
- Toda mudança gera auditoria com usuário, ação, recurso e detalhes.

## Pastas

```text
src/main/java/com/dda/metalurgica/estoque/
├── config/       SecurityConfig, JwtService, CORS, bootstrap, filtros JWT
├── controller/   Auth, Usuarios, Fabricantes, Fornecedores, Pastilhas,
│                 Movimentacoes, Alertas, Relatorios e Auditoria
├── domain/       Entidades JPA e enums
├── dto/          Request e response
├── exception/    Erros de domínio e GlobalExceptionHandler
├── repository/   Spring Data JPA com consultas parametrizadas
├── service/      Regras, transações e auditoria
└── validation/   Validação de movimentações
src/main/resources/db/migration/V1__schema.sql  Schema Flyway
src/test/         Testes de integração com MockMvc
```
