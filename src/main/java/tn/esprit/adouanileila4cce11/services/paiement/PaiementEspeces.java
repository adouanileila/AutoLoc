package tn.esprit.adouanileila4cce11.services.paiement;

import tn.esprit.adouanileila4cce11.domain.Paiement;

public class PaiementEspeces implements IModePaiement {

    @Override
    public Paiement payer(double montant) {
        System.out.println("Paiement en espèces : " + montant + " DT");
        return null;
    }
}