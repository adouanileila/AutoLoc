package tn.esprit.adouanileila4cce11.services.paiement;

public class TestRemboursement {

    public static void main(String[] args) {

        IModePaiement carte = new PaiementCarte();
        IModePaiement virement = new PaiementVirement();
        IModePaiement especes = new PaiementEspeces();

        carte.payer(100);
        virement.payer(200);
        especes.payer(50);

        System.out.println("Les trois modes acceptent le paiement.");
        System.out.println("Carte et virement sont remboursables.");
        System.out.println("Les espèces ne sont pas remboursables.");
    }
}