# DDA Metalúrgica - Gestão de Estoque de Pastilhas

Front-end React/Vite e API Spring Boot para gestão de estoque de pastilhas industriais.

## Terminologia

`Pastilha` e `DDA` vêm do enunciado do projeto. O material entregue não define a expansão de `DDA` nem descreve fisicamente a pastilha. Aqui, pastilha é o item de estoque com código, descrição, fabricante, aplicação e estoque mínimo.

## Antes de rodar

- JDK 21
- Node 20.19+ ou 22.12+
- npm

Não é preciso instalar Maven nem Docker. O backend usa o Maven Wrapper em `backend/mvnw`.

Instale as dependências do front-end uma vez:

```bash
cd frontend
npm ci
```

## Rodar os dois servidores

### Windows

Duplo clique em `start.cmd`, ou:

```powershell
.\start.cmd
```

### Linux

```bash
chmod +x ./start.sh
./start.sh
```

Cada script abre um terminal para a API e outro para o front-end. As janelas ficam abertas se o processo cair.

No Linux, o script procura `gnome-terminal`, `konsole`, `xfce4-terminal`, `mate-terminal`, `tilix`, `terminator`, `kitty`, `alacritty` ou `xterm`. Se não achar nenhum, mostra os comandos para rodar na mão.

## Rodar apenas a API

Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Linux:

```bash
cd backend
./mvnw spring-boot:run
```

O perfil padrão é `dev`. A API responde em `http://localhost:8080/api/v1`.

No dev, o banco é H2 em memória e o Swagger fica em:

- `http://localhost:8080/api/v1/swagger-ui.html`
- `http://localhost:8080/api/v1/actuator/health`

O login inicial é `gerente@dda.com.br` / `gerente123`. Para trocar, use as variáveis `BOOTSTRAP_GERENTE_NOME`, `BOOTSTRAP_GERENTE_EMAIL` e `BOOTSTRAP_GERENTE_SENHA`.

Testes:

```powershell
.\mvnw.cmd test
```

Ou, no Linux:

```bash
./mvnw test
```

Configuração, perfis, variáveis de ambiente e produção estão em `backend/README.md`.

## Rodar apenas o front-end

```bash
cd frontend
npm run dev
```

A porta vem de `$PORT`, ou `5173`. O Vite usa `strictPort`, então falha se a porta já estiver ocupada.

O front-end chama `/api/v1` e o Vite encaminha `/api` para `http://localhost:8080`. Se a API estiver em outro lugar:

```bash
VITE_API_PROXY_TARGET=http://localhost:8081
```

Para apontar para uma API já publicada, sem proxy:

```bash
VITE_API_BASE_URL=https://api.exemplo.com/api/v1
```

Em produção, use HTTPS.

Validação:

```bash
npm run build
npm audit --audit-level=high
```

## Pastas

- `frontend/`: React, Vite, TypeScript e Tailwind.
- `backend/`: Spring Boot, Flyway, testes e API.
- `backend/docs/openapi.yaml`: contrato da API.
- `backend/docs/context/`: cópia do relatório PJA e do plano de segurança.

O lockfile do front-end é `frontend/package-lock.json`. Não use pnpm dentro de `frontend`.

## Paginação e ordenação

- Listagens aceitam `page` (começa em `0`), `size` (`1` a `100`), `sort` e `direcao` (`ASC`/`DESC`).
- Sem nenhum desses parâmetros, a resposta continua sendo o array de antes.
- Com pelo menos um deles, a resposta passa a ser `{ conteudo, pagina, tamanho, totalElementos, totalPaginas, ultima }`.
- `sort` só aceita campos permitidos por endpoint; valores desconhecidos retornam `400`.
- `GET /pastilhas` também aceita `ativo=true|false`; sem o filtro, ativos e inativos continuam aparecendo.

## Segurança

- Login com JWT no header `Authorization`; o token fica só em memória no navegador.
- Sem sessão, cookie ou cadastro público.
- Senha com BCrypt e perfis `OPERADOR` e `GERENTE`.
- `OPERADOR` consulta catálogo, saldos e histórico e registra entradas e saídas.
- `GERENTE` cuida de cadastros, estoque mínimo, ajustes, alertas, relatórios, auditoria e usuários.
- Histórico e auditoria são somente leitura; `AJUSTE` é exclusivo do `GERENTE`.
- Login tem limite de tentativas e responde `429` quando excede.
- Erros seguem o mesmo formato e não devolvem stack trace.
- Entradas são validadas e as consultas JPA usam parâmetros.
- CORS usa origens explícitas, sem `*`.
- Produção usa HTTPS, direto ou atrás de proxy.
