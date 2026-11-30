package tn.esprit.adouanileila4cce11.services.paiement;

import tn.esprit.adouanileila4cce11.domain.Paiement;

public class PaiementVirement implements IModePaiement, IRemboursable {

    @Override
    public Paiement payer(double montant) {
        System.out.println("Paiement par virement : " + montant + " DT");
        return null;
    }

    @Override
    public void rembourser(Paiement paiement) {
        System.out.println("Remboursement par virement autorisé.");
    }
}