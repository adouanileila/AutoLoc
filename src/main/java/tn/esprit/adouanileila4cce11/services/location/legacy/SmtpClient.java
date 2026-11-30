
package tn.esprit.adouanileila4cce11.services.location.legacy;

public class SmtpClient {

    private final String serveur;
    private final int port;

    public SmtpClient(String serveur, int port) {
        this.serveur = serveur;
        this.port = port;
    }

    public void send(String destinataire, String message) {
        System.out.println("===== ENVOI EMAIL =====");
        System.out.println("Serveur SMTP : " + serveur);
        System.out.println("Port : " + port);
        System.out.println("Destinataire : " + destinataire);
        System.out.println("Message : " + message);
        System.out.println("=======================");
    }
}
