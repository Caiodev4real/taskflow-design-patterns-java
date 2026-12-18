# TaskFlow — Frontend autenticado

React + Vite + TypeScript + Tailwind. Node.js e npm. Execute `npm.cmd ci`, depois `npm.cmd run dev`. A API Spring Boot precisa estar executando na porta 8080. O proxy Vite encaminha /api para a API local.

Cadastre uma conta ou faça login. Seu JWT permanece apenas na memória e expira em aproximadamente 30 minutos. Atualizar a página exige novo login. Remover o token do cliente encerra a sessão local; não há revogação no servidor.

Os dados de exemplo do modo local antigo não são utilizados nesta versão autenticada. As tarefas anteriores sem dono não são migradas automaticamente. Consulte FULLSTACK.md na raiz para instruções e limites de segurança.
