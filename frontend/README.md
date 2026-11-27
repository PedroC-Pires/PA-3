# Front-end - Gestão de Estoque de Pastilhas

Interface React + Vite + TypeScript do sistema da DDA Metalúrgica. Tela, chamadas de API e estado de login ficam aqui. Não há dado mockado.

## Terminologia

`Pastilha` e `DDA` vêm do enunciado. O material não expande a sigla nem descreve o item fisicamente. Na interface, pastilha é o item de estoque mostrado com código, descrição, fabricante, aplicação e estoque mínimo.

## Requisitos

- Node 20.19+ ou 22.12+
- npm
- API rodando em `http://localhost:8080/api/v1`, ou outra URL configurada

Instale as dependências com o lockfile:

```bash
npm ci
```

Use apenas npm nesta pasta. O lockfile é `package-lock.json`. Não use pnpm aqui.

## Rodar

```bash
npm run dev
```

A porta sai de `$PORT`, ou `5173`. O Vite usa `strictPort`, então falha se `5173` já estiver ocupada.

Abra `http://localhost:5173`.

No dev, o login inicial do backend é `gerente@dda.com.br` / `gerente123`.

## Config da API

Por padrão o front-end chama `/api/v1`. O Vite encaminha `/api` para `http://localhost:8080`.

Se a API estiver em outra porta ou host:

```bash
VITE_API_PROXY_TARGET=http://localhost:8081
npm run dev
```

Para apontar direto para uma API publicada, sem proxy:

```bash
VITE_API_BASE_URL=https://api.exemplo.com/api/v1
npm run build
```

`VITE_API_BASE_URL` entra no bundle na hora do build. Trocar a variável depois de gerar `dist/` não muda o app. Em produção, use HTTPS.

## Login e perfis

O login chama `POST /auth/login`. O token JWT fica em memória, no `AuthContext`. Não usa `localStorage` nem `sessionStorage`, então recarregar a página desloga o usuário.

Perfis:

- `OPERADOR`: consulta pastilhas, saldos, fabricantes e fornecedores e registra entradas e saídas.
- `GERENTE`: também ajusta saldo, vê alertas, histórico, relatórios, auditoria e usuários e faz cadastros.

O menu esconde as telas de gerente para operador. As rotas de alertas, histórico, relatórios, auditoria e usuários são bloqueadas no cliente. O backend também valida todas as permissões, então o filtro do front-end é só conveniência de interface.

## Comandos

| Comando | O que faz |
| --- | --- |
| `npm run dev` | Sobe o Vite em modo dev |
| `npm run build` | Roda `tsc --noEmit` e gera `dist/` |
| `npm run typecheck` | Só checa os tipos |
| `npm run preview` | Serve `dist/` com o mesmo proxy de `/api` |
| `npm run format` | Formata `src/` e `vite.config.ts` com oxfmt |
| `npm audit --audit-level=high` | Checa vulnerabilidades nas dependências |

Não há suíte de testes configurada neste projeto.

## Pastas

```text
src/
├── api/         client.ts, endpoints.ts e types.ts
├── auth/        AuthContext com token e perfil em memória
├── components/  Sidebar, Header e componentes de UI
├── hooks/       useAsync e useHashRoute
├── lib/         formatação de datas, números e CNPJ
├── pages/       telas do sistema
├── App.tsx      rotas e bloqueio por perfil
└── routes.ts    lista de rotas e rotas de gerente
```

## Erros e renderização

As chamadas usam `fetch`. Quando a API responde fora de `2xx`, o client lança `ApiError` com o corpo padrão do backend (`erro`, `mensagem`, `status` e `validacoes`). Telas mostram esse erro ou um estado de conexão.

O React escapa texto por padrão. Não usamos `dangerouslySetInnerHTML`.
