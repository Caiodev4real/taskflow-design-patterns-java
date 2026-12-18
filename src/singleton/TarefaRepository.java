package singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Tarefa;

// Singleton: uma única instância do repositório durante a execução.
public final class TarefaRepository {
    private static final TarefaRepository INSTANCIA = new TarefaRepository();
    private final List<Tarefa> tarefas = new ArrayList<>();
    private int proximoId = 1;

    private TarefaRepository() {
    }

    public static TarefaRepository getInstancia() {
        return INSTANCIA;
    }

    public Tarefa salvar(String titulo) {
        Tarefa tarefa = new Tarefa(proximoId, titulo);
        tarefas.add(tarefa);
        proximoId++;
        return tarefa;
    }

    public List<Tarefa> listar() {
        return List.copyOf(tarefas);
    }

    public Optional<Tarefa> buscarPorId(int id) {
        return tarefas.stream()
                .filter(tarefa -> tarefa.getId() == id)
                .findFirst();
    }

    public boolean excluir(int id) {
        return tarefas.removeIf(tarefa -> tarefa.getId() == id);
    }
}
