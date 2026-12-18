# Prumo API

> API REST para gerenciamento de tarefas pessoais, com autenticação e isolamento de dados por usuário.

O **Prumo** é um projeto de portfólio que evoluiu de um exercício de Java puro para uma aplicação full stack de organização pessoal. Este repositório contém exclusivamente o backend.

## Origem e evolução

O projeto começou como **TaskFlow**, durante o bootcamp DIO + Itaú Java + IA — Backend, inicialmente para praticar os padrões de projeto Singleton, Strategy e Facade em Java. Na primeira versão, o sistema funcionava no terminal e armazenava tarefas em memória.

Após o bootcamp, o objetivo passou a ser praticar o desenvolvimento de um produto completo: a lógica de tarefas evoluiu para uma API REST com Spring Boot, persistência e validação de entrada. Com a criação de um frontend React e a implementação de autenticação, o projeto recebeu o nome **Prumo**, com identidade visual própria.

A versão original de estudos e o histórico de evolução estão preservados no [repositório TaskFlow Design Patterns](https://github.com/Caiodev4real/taskflow-design-patterns-java). As estratégias de notificação do exercício original não foram migradas para o MVP atual.

Este é um projeto pessoal de estudo, não um produto oficial do Itaú ou da DIO.

## Aplicação

- [Prumo Web — frontend React](https://github.com/Caiodev4real/prumo-web)
- [Projeto de origem — TaskFlow](https://github.com/Caiodev4real/taskflow-design-patterns-java)

## Tecnologias

| Tecnologia | Responsabilidade |
|---|---|
| Java 21 | Linguagem principal |
| Spring Boot 4.2.1 | Estrutura e configuração da API |
| Spring MVC | Endpoints REST |
| Spring Data JPA / Hibernate | Acesso e persistência de dados |
| H2 | Banco local persistente em arquivo; memória nos testes |
| Spring Security | Proteção das rotas e autenticação Bearer |
| JWT (HS256) | Identificação autenticada |
| BCrypt (custo 12) | Hash de senhas |
| Jakarta Validation | Validação dos dados de entrada |
| Maven Wrapper | Build e dependências |
| JUnit / MockMvc | Testes automatizados |

O driver e um perfil de SQL Server estão preparados, mas a integração real com SQL Server e migrations ainda não foram concluídas.

## Funcionalidades

- Cadastro e login com e-mail e senha.
- Emissão e validação de JWT com expiração.
- Senhas armazenadas como hash, nunca em texto puro.
- CRUD de tarefas, com título, descrição, estado, prioridade, categoria e prazo.
- Isolamento de dados: cada usuário consulta e modifica apenas suas próprias tarefas.
- Validação de DTOs e respostas HTTP apropriadas.
- Persistência local H2.

## Arquitetura

```mermaid
flowchart LR
    Web["Prumo Web · React"] -->|"HTTP / JSON / Bearer JWT"| Security["Spring Security"]
    Security --> Controller["Controllers"]
    Controller --> Service["Services"]
    Service --> Repository["Repositories"]
    Repository --> DB[("H2")]
```

```text
src/
├── main/
│   ├── java/br/com/taskflow/taskflow_api/
│   │   ├── controller/     # Rotas HTTP
│   │   ├── dto/            # Contratos de entrada e resposta
│   │   ├── model/          # Entidades persistentes
│   │   ├── repository/     # Repositórios Spring Data
│   │   ├── security/       # Configuração de autenticação
│   │   └── service/        # Regras e operações de negócio
│   └── resources/          # Configuração de execução
└── test/                   # Testes de integração
```

Os identificadores internos `taskflow-api` e `br.com.taskflow.taskflow_api` preservam a origem do projeto; a identidade pública é Prumo.

## Executar localmente

Pré-requisito: JDK 21. Não é necessário instalar Maven globalmente, pois o projeto inclui o Wrapper.

No Windows (PowerShell), na raiz deste repositório:

```powershell
java -version
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
./mvnw clean test
./mvnw spring-boot:run
```

A API usa `http://127.0.0.1:8080` e é acessível somente pela interface de loopback na configuração padrão. Inicie também o [frontend](https://github.com/Caiodev4real/prumo-web).

O banco H2 é criado em `./data/taskflow.mv.db`. Ele começa vazio em uma instalação nova; dados e credenciais de outros ambientes não são distribuídos. O arquivo e seu diretório devem permanecer fora do Git.

## Contrato REST

| Método | Rota | Autenticação | Sucesso |
|---|---|---|---|
| POST | /api/auth/register | Não | 201 |
| POST | /api/auth/login | Não | 200 |
| GET | /api/tasks | Bearer JWT | 200 |
| GET | /api/tasks/{id} | Bearer JWT | 200 |
| POST | /api/tasks | Bearer JWT | 201 |
| PUT | /api/tasks/{id} | Bearer JWT | 200 |
| DELETE | /api/tasks/{id} | Bearer JWT | 204 |

### Cadastro

```json
{
  "displayName": "Usuário de teste",
  "email": "demo@example.test",
  "password": "<sua-senha-de-teste>"
}
```

A senha deve ter pelo menos 12 caracteres e no máximo 72 bytes. O e-mail é normalizado, único e ainda não é confirmado por envio de mensagem. Use dados fictícios e uma senha exclusiva de teste.

Cadastro e login retornam `accessToken`, `tokenType`, `expiresIn` e `user` (id, displayName, email). Nunca compartilhe o token ou o hash.

### Criar tarefa

Envie `Authorization: Bearer <token>` e `Content-Type: application/json` no POST /api/tasks.

```json
{
  "title": "Estudar Spring Boot",
  "description": "Revisar o contrato REST",
  "status": "pendente",
  "priority": "alta",
  "category": "Estudos",
  "due": "2026-12-20"
}
```

Valores aceitos:

- status: pendente, andamento, concluida;
- priority: baixa, media, alta;
- category: Trabalho, Estudos, Pessoal, Projetos;
- due: data ISO AAAA-MM-DD.

A resposta acrescenta id (UUID) e createdAt (UTC). O proprietário é identificado exclusivamente pelo token no servidor. Tarefas de outra conta retornam 404. Dados inválidos retornam 400; credenciais ausentes ou inválidas retornam 401.

Os exemplos de `requests.http` são fictícios. Não escreva tokens ou credenciais reais em arquivos rastreados.

## Segurança e limites do MVP

A chave JWT não está no código. Se não for fornecida por variável de ambiente privada `TASKFLOW_JWT_SECRET` (Base64 de pelo menos 32 bytes aleatórios), a API gera uma chave efêmera a cada inicialização local. O token expira em aproximadamente 30 minutos. A aplicação não usa cookies automáticos para autenticação, e o frontend guarda o token somente em memória.

O logout encerra a sessão no navegador, mas não revoga tokens já emitidos no servidor. Ainda não há refresh tokens, verificação de e-mail, recuperação de senha, controle de tentativas de login ou migrações versionadas para produção. Esta versão não deve ser exposta diretamente à Internet. HTTPS, controles adicionais de sessão, política de chaves e revisão de segurança são pré-requisitos para deploy.

Tarefas da versão anterior sem login não são atribuídas a contas novas automaticamente. Uma migração local explícita e com backup é necessária para recuperá-las.

## Testes

```powershell
.\mvnw.cmd clean test
```

Os testes cobrem inicialização, cadastro/login, hash de senha, JWT inválido ou ausente, CRUD autenticado, isolamento entre usuários, validação de entrada e preservação de tarefas legadas. Na versão local validada, os sete testes do backend passaram.

## Roadmap

- [x] API REST e CRUD.
- [x] Persistência local.
- [x] Cadastro e autenticação JWT.
- [x] Separação de dados por usuário.
- [ ] SQL Server e migrations Flyway.
- [ ] Melhoria de autorização e ciclo de vida de sessões.
- [ ] Documentação OpenAPI.
- [ ] Assistente de IA (planejado, não implementado).
- [ ] Pipeline de CI e deploy com segurança.

## Autor

**Caio Augusto** — estudante de Análise e Desenvolvimento de Sistemas, com foco em desenvolvimento backend.

[GitHub](https://github.com/Caiodev4real)
