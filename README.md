# TaskFlow Design Patterns — Java

Sistema de gerenciamento de tarefas executado no terminal, desenvolvido como projeto de estudo para o desafio de Design Patterns do bootcamp DIO + Itaú.

O objetivo é demonstrar, em um cenário prático, a aplicação de **Singleton, Strategy e Facade** com Java puro, sem frameworks ou dependências externas.

## Funcionalidades

- Cadastrar tarefas com identificadores únicos.
- Listar tarefas e acompanhar o total de pendentes e concluídas.
- Concluir e excluir tarefas pelo ID.
- Alternar entre notificações por e-mail, SMS e WhatsApp.
- Validar títulos, opções do menu e IDs informados.

As tarefas são mantidas em memória durante a execução. As notificações são simulações no terminal, sem integração com serviços externos.

## Tecnologias

- Java 21 (JDK)
- Programação orientada a objetos
- Collections, Streams e Optional
- Design Patterns GoF
- Git e GitHub

## Padrões de projeto

| Padrão | Categoria | Implementação | Benefício |
|---|---|---|---|
| Singleton | Criacional | `TarefaRepository` | Mantém uma única instância compartilhada do repositório. |
| Strategy | Comportamental | `Notificacao` e suas implementações | Permite trocar o canal de notificação sem alterar a lógica de tarefas. |
| Facade | Estrutural | `TarefaFacade` | Simplifica o acesso às operações e coordena os componentes internos. |

### Singleton

O repositório possui construtor privado e uma instância estática disponibilizada pelo método `getInstancia()`. Dessa forma, diferentes objetos da fachada acessam a mesma coleção de tarefas. A aplicação é de terminal e utiliza uma única thread; o repositório não foi projetado para acesso concorrente.

### Strategy

A interface `Notificacao` define o contrato `enviar(String mensagem)`. As classes de e-mail, SMS e WhatsApp implementam esse contrato. A fachada trabalha com a abstração, permitindo substituir a estratégia durante a execução.

### Facade

O menu utiliza a classe `TarefaFacade` para criar, listar, concluir e excluir tarefas. A fachada coordena o repositório e as notificações, evitando que o menu precise conhecer os detalhes de cada operação.

## Arquitetura

```mermaid
flowchart TD
    M["Main (menu)"] --> F["TarefaFacade"]
    F --> R["TarefaRepository (Singleton)"]
    R --> T["Tarefa"]
    F --> N["Notificacao (Strategy)"]
    N -. implementação .-> E["NotificacaoEmail"]
    N -. implementação .-> S["NotificacaoSMS"]
    N -. implementação .-> W["NotificacaoWhatsApp"]
```

## Estrutura do projeto

```text
taskflow-design-patterns-java/
├── src/
│   ├── Main.java
│   ├── model/
│   │   └── Tarefa.java
│   ├── singleton/
│   │   └── TarefaRepository.java
│   ├── strategy/
│   │   ├── Notificacao.java
│   │   ├── NotificacaoEmail.java
│   │   ├── NotificacaoSMS.java
│   │   └── NotificacaoWhatsApp.java
│   └── facade/
│       └── TarefaFacade.java
├── test/
│   └── TaskFlowTest.java
├── executar.bat
├── testar.bat
├── .gitignore
└── README.md
```

A pasta `out/` é criada durante a compilação e não é versionada.

## Como executar

É necessário ter o JDK 21 instalado e configurado no PATH. Confira com:

```bash
java -version
javac -version
```

Abra um terminal na pasta raiz do projeto.

### Windows (PowerShell)

```powershell
.\executar.bat
```

Ou compile e execute manualmente:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

### Linux/macOS

```bash
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/Main.java
java -cp out Main
```

## Demonstração

```text
=================================
       TASKFLOW | JAVA
=================================
1 - Criar tarefa
2 - Listar tarefas
3 - Concluir tarefa
4 - Excluir tarefa
5 - Configurar notificações
0 - Sair
=================================
Escolha uma opção: 1
Título da tarefa: Estudar Java
[E-mail - simulação] Tarefa criada: Estudar Java
Tarefa criada! ID: 1
```

Use a opção 5 para trocar o canal de notificação e, em seguida, crie ou conclua uma tarefa para observar o novo comportamento.

## Testes

Os testes são executados sem JUnit ou outras bibliotecas. A classe `TaskFlowTest` contém 14 verificações e encerra a execução com erro caso alguma falhe.

No Windows:

```powershell
.\testar.bat
```

No Linux/macOS (ou em um terminal Bash):

```bash
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/Main.java test/TaskFlowTest.java
java -cp out TaskFlowTest
```

As verificações incluem unicidade do Singleton, compartilhamento do repositório, substituição da Strategy, cadastro, conclusão, exclusão e tratamento de dados inválidos.

## Aprendizados e próximos passos

O projeto demonstra a separação de responsabilidades por meio de classes e interfaces. A Strategy também permite adicionar novos canais de notificação sem modificar as estratégias existentes.

Possíveis evoluções:

- Persistência de tarefas utilizando banco de dados.
- Edição, prioridade e prazo de vencimento.
- API REST com Spring Boot.
- Testes adicionais e integração contínua.

## Referência

- [Laboratório de padrões de projeto com Java puro — DIO](https://github.com/digitalinnovationone/lab-padroes-projeto-java)

Projeto de estudo com implementação própria assistida por IA, inspirado nos padrões apresentados no laboratório.
