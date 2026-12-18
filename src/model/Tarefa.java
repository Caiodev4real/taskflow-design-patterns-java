package model;

public class Tarefa {
    private final int id;
    private final String titulo;
    private boolean concluida;

    public Tarefa(int id, String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título não pode estar vazio.");
        }
        this.id = id;
        this.titulo = titulo.trim();
        this.concluida = false;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isConcluida() {
        return concluida;
    }

    public void concluir() {
        concluida = true;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s", id, titulo,
                concluida ? "Concluída" : "Pendente");
    }
}
