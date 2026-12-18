# Prumo Web

**Organize seu dia. Encontre sua direção.**

Prumo é um gerenciador de tarefas com dashboard, Kanban, calendário, filtros e workspace individual. A aplicação foi construída com React e consome uma API REST própria desenvolvida em Java com Spring Boot.

![Ícone Prumo](public/prumo.svg)

## Origem do projeto

A ideia surgiu como **TaskFlow**, um exercício de Java puro no bootcamp DIO + Itaú Java + IA — Backend para praticar padrões de projeto. Depois, buscando aplicar os conhecimentos de backend a um projeto full stack, o sistema ganhou uma API Spring Boot, banco de dados e interface web.

Da criação do frontend, do login e da vontade de construir um produto com identidade própria, nasceu o **Prumo**. O sistema mantém a proposta inicial de organização de tarefas e é um projeto pessoal de portfólio, não um produto oficial do Itaú ou da DIO.

- [Prumo API — backend Spring Boot](https://github.com/Caiodev4real/prumo-api)
- [Histórico e exercício original TaskFlow](https://github.com/Caiodev4real/taskflow-design-patterns-java)

## Funcionalidades

- Login e cadastro.
- Identificação dinâmica do usuário.
- Dashboard com totais, tarefas em andamento, concluídas, vencidas e progresso.
- Quadro Kanban de três estados, inclusive arrastar e soltar.
- CRUD de tarefas.
- Categorias e prioridades.
- Busca, filtros e ordenação por prazo.
- Lista de tarefas e calendário mensal.
- Logout e expiração da sessão.
- Identidade própria em tema escuro com roxo e layout responsivo.

As tarefas são persistidas pela API, não no navegador. Cada conta possui seu próprio conjunto de tarefas.

## Tecnologias

| Tecnologia | Finalidade |
|---|---|
| React | Componentização e estado |
| TypeScript | Modelagem tipada |
| Vite | Desenvolvimento e build |
| Tailwind CSS 4 | Estilização e responsividade |
| Lucide React | Ícones |
| Fetch API | Comunicação HTTP |

## Execução local

Pré-requisitos: Node.js 24 LTS (ou uma versão compatível com as dependências do projeto), npm e [Prumo API](https://github.com/Caiodev4real/prumo-api) em operação na porta 8080.

Primeiro, inicie o backend em outro terminal:
```powershell
.\mvnw.cmd spring-boot:run
```

Depois, na raiz deste repositório:
```powershell
npm.cmd ci
npm.cmd run dev
```

Abra a URL indicada pelo Vite, normalmente `http://127.0.0.1:5173`.

No Linux/macOS, use `npm ci` e `npm run dev`.

O proxy de desenvolvimento do Vite encaminha as requisições de `/api` para `http://127.0.0.1:8080`. Não há necessidade de desabilitar o CORS no navegador. Crie contas de teste com endereços fictícios, como `demo@example.test`, e senhas exclusivas para esse ambiente. Não utilize senhas pessoais ou corporativas.

## Organização

```text
public/
└── prumo.svg        # Marca e favicon
src/
├── AuthGate.tsx     # Login, cadastro e sessão
├── App.tsx          # Dashboard, Kanban, lista e calendário
├── config.ts        # Contrato e configuração do adaptador autenticado
├── httpRepository.ts# Comunicação HTTP
├── repository.ts    # Interface de persistência
├── tasks.ts         # Tipos e funções de domínio
├── styles.css       # Identidade visual do Prumo
└── main.tsx         # Inicialização
tests/               # Testes de lógica e repositório
```

## Autenticação e tratamento de falhas

- O frontend envia o JWT no cabeçalho Authorization: Bearer.
- O JWT é armazenado apenas em memória, não em localStorage.
- Atualizar a página exige novo login. Logout elimina a sessão do cliente; a revogação de tokens no servidor ainda não foi implementada.
- Mensagens de autenticação são apresentadas de maneira amigável. O aplicativo não deve expor detalhes internos de infraestrutura ao usuário; o tratamento centralizado de erros técnicos ainda é uma melhoria planejada.
- O servidor é responsável pela autorização de cada operação. A interface não substitui validações do backend.

O projeto é um MVP local. Não deve ser publicado como aplicação de produção sem HTTPS e melhorias de segurança no backend.

## Testes e build

```powershell
npm.cmd test
npm.cmd run build
```

Os quatro testes do frontend cobrem indicadores, filtros, operações locais de teste, validação e adaptador HTTP. A versão com autenticação também foi validada em integração com a API real, incluindo cadastro, login, criação de tarefa, logout e novo login.

## Roadmap

- [x] Identidade visual própria e design responsivo.
- [x] Dashboard, lista, calendário e Kanban.
- [x] Integração REST.
- [x] Cadastro e login.
- [ ] Categorias personalizadas.
- [ ] Tratamento centralizado de erros.
- [ ] Assistente de IA.
- [ ] Testes E2E versionados e CI.
- [ ] Deploy seguro.

## Autor

**Caio Augusto** — estudante de Análise e Desenvolvimento de Sistemas, em desenvolvimento de competências full stack com foco backend.

[GitHub](https://github.com/Caiodev4real)
