package strategy;

// Strategy: contrato comum para diferentes formas de notificação.
public interface Notificacao {
    void enviar(String mensagem);
}
