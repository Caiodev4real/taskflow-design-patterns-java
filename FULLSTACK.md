# TaskFlow Java — Full Stack com autenticação (MVP local)

Evolução do projeto de terminal para API Spring Boot e interface React. A versão de terminal e a versão C# não precisam ser alteradas.

## Atualização da branch authentication

1. Confirme que está na branch `feature/authentication` e sem alterações locais não salvas.
2. Pare o backend e o frontend (Ctrl+C nos respectivos terminais).
3. Faça um backup da pasta `backend/data` fora do repositório antes de qualquer mudança de esquema. Contém dados pessoais; não envie, não publique e não inclua no Git.
4. Extraia o ZIP na raiz do repositório, substituindo os arquivos de código de backend/frontend. O ZIP não contém `data/`, `node_modules/`, `target/`, `.env`, chaves nem banco.
5. Execute os testes e inicie os dois servidores:

Terminal 1:
```powershell
cd C:\projetos\taskflow-design-patterns-java\backend
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Terminal 2:
```powershell
cd C:\projetos\taskflow-design-patterns-java\frontend
npm.cmd ci
npm.cmd run dev
```

Abra a URL indicada pelo Vite (normalmente http://127.0.0.1:5173). Cadastre uma conta pessoal de teste e crie tarefas. Use e-mail fictício para teste e uma senha única (mínimo 12 caracteres, máximo 72 bytes). Não use senha da empresa.

## API

POST /api/auth/register — 201
```json
{"displayName":"Usuário de teste","email":"demo@example.test","password":"<senha-de-teste>"}
```
POST /api/auth/login — 200
```json
{"email":"demo@example.test","password":"<senha-de-teste>"}
```
Os dois endpoints retornam accessToken, tokenType (Bearer), expiresIn (1800 segundos), e user (id, displayName, email). Não retornam o hash da senha. A resposta de autenticação desabilita cache. Não compartilhe o token.

Todas as rotas de tarefas exigem Authorization: Bearer <token>.
- GET /api/tasks (200)
- GET /api/tasks/{id} (200)
- POST /api/tasks (201)
- PUT /api/tasks/{id} (200)
- DELETE /api/tasks/{id} (204)

O corpo da tarefa preserva o contrato anterior: title, description, status, priority, category, due (YYYY-MM-DD). A resposta possui id e createdAt. O dono é derivado exclusivamente do JWT validado pelo servidor, nunca do corpo enviado pelo cliente. Tarefas de outra conta retornam 404.

## Decisões de segurança

- Spring Security OAuth2 Resource Server valida JWT (HS256 e issuer).
- Senhas são armazenadas como hash BCrypt com custo 12; não como texto puro.
- Uma chave aleatória de 256 bits é criada a cada inicialização local se nenhuma chave de ambiente for fornecida; nenhuma chave está no Git.
- Opcional: forneça TASKFLOW_JWT_SECRET com valor Base64 de pelo menos 32 bytes aleatórios, por ambiente privado. Não coloque o valor no frontend, código, logs, README, terminal compartilhado ou Git.
- Tokens expiram em aproximadamente 30 minutos e ficam apenas na memória do React. Atualizar a página ou fechar a aba exige novo login. Logout remove o token do cliente, não revoga cópias previamente emitidas no servidor. Tokens já emitidos permanecem válidos até expirar (ou reiniciar a API com chave efêmera). Não há refresh token.
- HTTP local sem cookies automáticos, com API e Vite restritos ao loopback. O Vite encaminha /api ao backend. A proteção CSRF padrão é desativada somente neste desenho stateless com Bearer explícito.
- Não exponha este MVP na Internet: HTTPS, controle de tentativas de login, recuperação/verificação de e-mail, revogação de sessões, política de chave persistente e migrations versionadas precisam ser implementados antes de produção.
- O perfil SQL Server anterior permanece como preparação e ainda não foi validado; o banco padrão é H2 persistente local.

## Tarefas antigas

O novo campo owner_id é nullable para que o Hibernate possa preservar os registros antigos. Tarefas da versão sem login permanecem no banco sem dono e ficam ocultas para todas as contas. Não há atribuição silenciosa à primeira conta cadastrada. Para recuperar tarefas anteriores, uma migração local explícita com backup e conferência do proprietário deve ser realizada separadamente.

## Testes

O backend possui testes de cadastro/login/hash, acesso sem JWT, CRUD autenticado, isolamento entre contas, dados inválidos e preservação de tarefas legadas. O frontend mantém testes de lógica e adaptador HTTP. Use `npm.cmd test` e `npm.cmd run build`.

Após testar localmente, revise o Git antes de publicar: proteja banco, variáveis de ambiente, credenciais reais e informações de trabalho. Nenhuma credencial de produção está incluída. Dados de API em requests.http são exemplos fictícios.
