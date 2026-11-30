package tn.esprit.adouanileila4cce11.services.paiement;

import tn.esprit.adouanileila4cce11.domain.Paiement;

public interface IModePaiement {
    Paiement payer(double montant);
}