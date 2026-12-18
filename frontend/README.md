# TaskFlow — Frontend

React + Vite + TypeScript + Tailwind. Use Node.js e npm (no PowerShell corporativo, `npm.cmd`).

```powershell
npm.cmd ci
npm.cmd run dev
```

A aplicação usa por padrão a API REST Spring Boot em 127.0.0.1:8080, via proxy do Vite. Veja as instruções de execução no documento de integração do pacote. As tarefas estão no banco da API, não no navegador. Para executar a interface como demonstração isolada, crie `.env.local` com `VITE_TASKFLOW_MODE=local` e reinicie o Vite. Os dados desse modo são separados e não se sincronizam automaticamente.

```powershell
npm.cmd test
npm.cmd run build
```

Para produção, sirva o build atrás de um servidor que encaminhe /api/ ao backend. A API ainda é local e não possui autenticação; não a exponha publicamente.
