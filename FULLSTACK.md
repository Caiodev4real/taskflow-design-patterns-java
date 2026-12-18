# TaskFlow Java — Full Stack

Evolução independente do projeto de Design Patterns. Este pacote possui apenas as novas pastas `backend` e `frontend`, para incluir no repositório `taskflow-design-patterns-java` na branch `feature/fullstack`. Os arquivos originais `src/`, `test/`, `executar.bat`, `testar.bat` e o README original do repositório não precisam ser substituídos.

## Instalação no Windows

1. Faça backup de quaisquer alterações novas que você tenha feito em `backend/` e `frontend/`.
2. Extraia as duas pastas do ZIP na raiz do repositório em `C:\projetos\taskflow-design-patterns-java`. O backend já preparado pelo Spring Initializr pode ser substituído pelos arquivos novos, desde que ainda seja a base vazia.
3. Abra dois terminais no VS Code.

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

Abra http://127.0.0.1:5173 (ou a porta mostrada pelo Vite).
O backend fica em http://127.0.0.1:8080. O proxy do Vite encaminha /api ao backend, evitando CORS no ambiente de desenvolvimento. O servidor é restrito ao loopback; não há login nem autorização nesta etapa. Não publique a API sem autenticação e revisão de segurança.

## Contrato da API implementado

| Método | Caminho | Resposta |
| --- | --- | --- |
| GET | /api/tasks | 200 e lista de tarefas |
| GET | /api/tasks/{id} | 200 e tarefa |
| POST | /api/tasks | 201 e tarefa criada |
| PUT | /api/tasks/{id} | 200 e tarefa atualizada |
| DELETE | /api/tasks/{id} | 204 |

ID inexistente retorna 404. Dados com validação inválida retornam 400. A criação e a atualização exigem o mesmo DTO:

```json
{
  "title": "Estudar Spring Boot",
  "description": "Criar a API do TaskFlow",
  "status": "pendente",
  "priority": "alta",
  "category": "Estudos",
  "due": "2026-12-20"
}
```

A resposta contém os mesmos campos, além de `id` (UUID em texto) e `createdAt` (data e hora ISO-8601 em UTC).
Valores aceitos:
- status: pendente, andamento, concluida;
- priority: baixa, media, alta;
- category: Trabalho, Estudos, Pessoal, Projetos.
- due: data ISO (YYYY-MM-DD). Prazos no passado são permitidos para representar tarefas vencidas.

## Organização e responsabilidades

- Controller: HTTP e validação de entrada.
- DTO (records): contrato JSON de entrada e saída.
- Service: operações de negócio e transações.
- Repository: persistência pelo Spring Data JPA.
- Entity: representação persistente de tarefa.
- Frontend: React + TypeScript + Tailwind + adaptador HTTP; indicadores e filtros calculados a partir da lista JSON.

A API usa banco H2 persistente em arquivo (`backend/data/`). O banco inicia vazio e os dados permanecem ao reiniciar a aplicação. Os dados de exemplo da primeira versão local do frontend não são importados automaticamente. O diretório de dados é ignorado pelo Git. Para testes, é usado H2 em memória separado dos seus dados.

## SQL Server

O driver está incluído e existe um perfil `sqlserver` que lê TASKFLOW_DB_URL, TASKFLOW_DB_USER e TASKFLOW_DB_PASSWORD do ambiente. Ainda é necessário provisionar a tabela com um mecanismo de migração e testar o perfil com uma instância SQL Server; o perfil usa ddl-auto=validate e não cria tabelas automaticamente. Não compartilhe credenciais, nem configure a API pessoal para utilizar bancos da empresa.

## Design Patterns

O projeto de terminal anterior permanece intacto. A nova API possui uma camada Service que oferece operações de negócio à camada Controller, semelhante à Facade anterior; usa DI gerenciada pelo Spring em vez de Singleton manual. O JPA passa a substituir o repositório em memória. As estratégias de notificação de e-mail/SMS/WhatsApp não foram transportadas neste MVP; poderão ser integradas sem serviços reais inicialmente.

## Próximos passos

- Executar testes com SQL Server e criar migrations.
- Implementar autenticação e autorização antes de qualquer publicação.
- Evoluir regras de negócio de datas, perfis e notificações.
- Adicionar CI e testes de navegador no repositório.
