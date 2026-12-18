import java.util.ArrayList;
import java.util.List;
import facade.TarefaFacade;
import model.Tarefa;
import singleton.TarefaRepository;

public class TaskFlowTest {
    private static int verificacoes = 0;

    public static void main(String[] args) {
        TarefaRepository repository = TarefaRepository.getInstancia();
        verificar(repository == TarefaRepository.getInstancia(), "Singleton");

        List<String> mensagensEmail = new ArrayList<>();
        List<String> mensagensSms = new ArrayList<>();
        TarefaFacade facade = new TarefaFacade(mensagensEmail::add);
        TarefaFacade outraFacade = new TarefaFacade(mensagensSms::add);

        Tarefa primeira = facade.criarTarefa("  Estudar Java  ");
        Tarefa segunda = facade.criarTarefa("Revisar SOLID");
        verificar(primeira.getId() != segunda.getId(), "IDs únicos");
        verificar(primeira.getTitulo().equals("Estudar Java"), "Título normalizado");
        verificar(!primeira.isConcluida(), "Estado inicial pendente");
        verificar(outraFacade.listarTarefas().size() == 2, "Repositório compartilhado");
        verificar(mensagensEmail.size() == 2, "Strategy inicial usada");

        facade.configurarNotificacao(mensagensSms::add);
        facade.concluirTarefa(primeira.getId());
        verificar(primeira.isConcluida(), "Conclusão da tarefa");
        verificar(mensagensSms.size() == 1 && mensagensEmail.size() == 2,
                "Strategy substituída em execução");

        esperarErro(IllegalStateException.class, () -> facade.concluirTarefa(primeira.getId()),
                "Conclusão duplicada");
        esperarErro(IllegalArgumentException.class, () -> facade.criarTarefa("  "),
                "Título vazio");
        verificar(facade.listarTarefas().size() == 2, "Cadastro inválido não altera lista");
        esperarErro(IllegalArgumentException.class, () -> facade.concluirTarefa(999),
                "ID inexistente");

        facade.excluirTarefa(segunda.getId());
        verificar(facade.listarTarefas().size() == 1, "Exclusão");
        esperarErro(IllegalArgumentException.class, () -> facade.excluirTarefa(segunda.getId()),
                "Exclusão inexistente");

        System.out.printf("%d verificações passaram!%n", verificacoes);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("Falhou: " + descricao);
        }
        verificacoes++;
        System.out.println("OK - " + descricao);
    }

    private static void esperarErro(Class<? extends RuntimeException> tipo,
                                    Runnable acao, String descricao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            verificar(tipo.isInstance(e), descricao);
            return;
        }
        throw new AssertionError("Exceção esperada: " + descricao);
    }
}
