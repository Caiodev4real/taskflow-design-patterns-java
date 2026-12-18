package strategy;

public class NotificacaoEmail implements Notificacao {

    @Override
    public void enviar(String mensagem) {
        System.out.println("[E-mail - simulação] " + mensagem);
    }
}
