
package tn.esprit.adouanileila4cce11.services.location.legacy;

public class SmsGateway {

    private final String url;

    public SmsGateway(String url) {
        this.url = url;
    }

    public void send(String telephone, String message) {
        System.out.println("===== ENVOI SMS =====");
        System.out.println("Passerelle SMS : " + url);
        System.out.println("Téléphone : " + telephone);
        System.out.println("Message : " + message);
        System.out.println("=====================");
    }
}
