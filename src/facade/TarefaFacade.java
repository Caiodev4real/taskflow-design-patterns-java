package facade;

import java.util.List;
import java.util.Objects;
import model.Tarefa;
import singleton.TarefaRepository;
import strategy.Notificacao;

// Facade: oferece operações simples e coordena repositório e notificações.
public class TarefaFacade {
    private final TarefaRepository repository = TarefaRepository.getInstancia();
    private Notificacao notificacao;

    public TarefaFacade(Notificacao notificacao) {
        configurarNotificacao(notificacao);
    }

    public void configurarNotificacao(Notificacao notificacao) {
        this.notificacao = Objects.requireNonNull(notificacao);
    }

    public Tarefa criarTarefa(String titulo) {
        Tarefa tarefa = repository.salvar(titulo);
        notificacao.enviar("Tarefa criada: " + tarefa.getTitulo());
        return tarefa;
    }

    public List<Tarefa> listarTarefas() {
        return repository.listar();
    }

    public void concluirTarefa(int id) {
        Tarefa tarefa = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada."));

        if (tarefa.isConcluida()) {
            throw new IllegalStateException("A tarefa já está concluída.");
        }

        tarefa.concluir();
        notificacao.enviar("Tarefa concluída: " + tarefa.getTitulo());
    }

    public void excluirTarefa(int id) {
        if (!repository.excluir(id)) {
            throw new IllegalArgumentException("Tarefa não encontrada.");
        }
    }
}
