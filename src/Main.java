import java.util.List;
import java.util.Scanner;
import facade.TarefaFacade;
import model.Tarefa;
import strategy.NotificacaoEmail;
import strategy.NotificacaoSMS;
import strategy.NotificacaoWhatsApp;

public class Main {

    public static void main(String[] args) {
        TarefaFacade facade = new TarefaFacade(new NotificacaoEmail());

        try (Scanner scanner = new Scanner(System.in)) {
            boolean executando = true;

            while (executando) {
                exibirMenu();
                if (!scanner.hasNextLine()) {
                    break;
                }
                String opcao = scanner.nextLine().trim();

                try {
                    switch (opcao) {
                        case "1" -> {
                            System.out.print("Título da tarefa: ");
                            if (!scanner.hasNextLine()) return;
                            Tarefa tarefa = facade.criarTarefa(scanner.nextLine());
                            System.out.println("Tarefa criada! ID: " + tarefa.getId());
                        }
                        case "2" -> listar(facade);
                        case "3" -> {
                            System.out.print("ID da tarefa: ");
                            if (!scanner.hasNextLine()) return;
                            facade.concluirTarefa(lerId(scanner));
                            System.out.println("Tarefa concluída!");
                        }
                        case "4" -> {
                            System.out.print("ID da tarefa: ");
                            if (!scanner.hasNextLine()) return;
                            facade.excluirTarefa(lerId(scanner));
                            System.out.println("Tarefa excluída!");
                        }
                        case "5" -> {
                            if (!configurarNotificacao(scanner, facade)) return;
                        }
                        case "0" -> executando = false;
                        default -> System.out.println("Opção inválida. Tente novamente.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Informe um ID numérico válido.");
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Atenção: " + e.getMessage());
                }
            }
        }
        System.out.println("TaskFlow encerrado. Até logo!");
    }

    private static void exibirMenu() {
        System.out.println("""
                
                =================================
                       TASKFLOW | JAVA
                =================================
                1 - Criar tarefa
                2 - Listar tarefas
                3 - Concluir tarefa
                4 - Excluir tarefa
                5 - Configurar notificações
                0 - Sair
                =================================""");
        System.out.print("Escolha uma opção: ");
    }

    private static int lerId(Scanner scanner) {
        int id = Integer.parseInt(scanner.nextLine().trim());
        if (id <= 0) {
            throw new IllegalArgumentException("Informe um ID positivo.");
        }
        return id;
    }

    private static void listar(TarefaFacade facade) {
        List<Tarefa> tarefas = facade.listarTarefas();
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa cadastrada.");
            return;
        }

        System.out.println("\nMinhas tarefas:");
        tarefas.forEach(System.out::println);
        long concluidas = tarefas.stream().filter(Tarefa::isConcluida).count();
        System.out.printf("Total: %d | Concluídas: %d | Pendentes: %d%n",
                tarefas.size(), concluidas, tarefas.size() - concluidas);
    }

    private static boolean configurarNotificacao(Scanner scanner, TarefaFacade facade) {
        System.out.println("""
                1 - E-mail
                2 - SMS
                3 - WhatsApp""");
        System.out.print("Selecione o canal: ");
        if (!scanner.hasNextLine()) return false;

        switch (scanner.nextLine().trim()) {
            case "1" -> facade.configurarNotificacao(new NotificacaoEmail());
            case "2" -> facade.configurarNotificacao(new NotificacaoSMS());
            case "3" -> facade.configurarNotificacao(new NotificacaoWhatsApp());
            default -> {
                System.out.println("Canal inválido. Configuração mantida.");
                return true;
            }
        }
        System.out.println("Canal alterado com sucesso! (Simulação)");
        return true;
    }
}
