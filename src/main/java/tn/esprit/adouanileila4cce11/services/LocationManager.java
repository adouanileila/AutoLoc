
package tn.esprit.adouanileila4cce11.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.esprit.adouanileila4cce11.domain.Contrat;
import tn.esprit.adouanileila4cce11.domain.ModePaiement;
import tn.esprit.adouanileila4cce11.domain.Paiement;
import tn.esprit.adouanileila4cce11.domain.Reservation;
import tn.esprit.adouanileila4cce11.domain.TypeClient;
import tn.esprit.adouanileila4cce11.repository.IContratRepository;
import tn.esprit.adouanileila4cce11.repository.IReservationRepository;
import tn.esprit.adouanileila4cce11.services.location.legacy.SmsGateway;
import tn.esprit.adouanileila4cce11.services.location.legacy.SmtpClient;

@Service
public class LocationManager {

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IContratRepository contratRepository;

    public Contrat confirmerReservation(
            Long reservationId,
            String modePaiement,
            String codePromo,
            String canal) {

        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() ->
                        new RuntimeException("Reservation introuvable"));

        // 1. Disponibilité du véhicule
        for (Reservation x : reservationRepository.findAll()) {
            if (x.getVehicule() != null
                    && x.getVehicule().getIdVehicule()
                    .equals(r.getVehicule().getIdVehicule())
                    && !x.getIdReservation().equals(r.getIdReservation())
                    && !(r.getDateFin().isBefore(x.getDateDebut())
                    || r.getDateDebut().isAfter(x.getDateFin()))) {

                throw new RuntimeException("Vehicule indisponible");
            }
        }

        // 2. Tarif de base
        long jours = ChronoUnit.DAYS.between(
                r.getDateDebut(), r.getDateFin()) + 1;

        BigDecimal montant = r.getVehicule().getTarifJournalier()
                .multiply(BigDecimal.valueOf(jours));

        // 3. Remises
        TypeClient type = r.getClient().getType();

        if (type == TypeClient.PARTICULIER) {
            if (jours >= 7) {
                montant = montant.multiply(new BigDecimal("0.90"));
            }
        } else if (type == TypeClient.ENTREPRISE) {
            montant = montant.multiply(new BigDecimal("0.85"));
        } else if (type == TypeClient.VIP) {
            montant = montant.multiply(new BigDecimal("0.80"));
        }

        if ("BIENVENUE".equals(codePromo)) {
            montant = montant.subtract(new BigDecimal("20"));
        }

        // 4. Paiement
        Paiement p = new Paiement();
        p.setDatePaiement(LocalDate.now());

        if ("CARTE".equals(modePaiement)) {
            System.out.println("Debit de la carte bancaire...");
            montant = montant.multiply(new BigDecimal("1.01"));
            p.setModePaiement(ModePaiement.CARTE);

        } else if ("VIREMENT".equals(modePaiement)) {
            System.out.println("Attente du virement...");
            p.setModePaiement(ModePaiement.VIREMENT);

        } else if ("ESPECES".equals(modePaiement)) {
            System.out.println("Encaissement en especes a l'agence");
            p.setModePaiement(ModePaiement.ESPECES);

        } else {
            throw new RuntimeException(
                    "Mode de paiement inconnu : " + modePaiement);
        }

        p.setMontant(montant);

        // 5. Contrat
        Contrat c = new Contrat();
        c.setDateSignature(LocalDate.now());
        c.setMontantTotal(montant);
        c.setValide(true);

        // Associer le contrat à la réservation
        c.setReservation(r);

        c.getPaiements().add(p);
        p.setContrat(c);

        Contrat res = contratRepository.save(c);

        // 6. Notification
        String message = "Contrat " + res.getIdContrat() + " confirme";

        if ("EMAIL".equals(canal)) {
            SmtpClient smtp = new SmtpClient("smtp.autoloc.tn", 25);
            smtp.send(r.getClient().getEmail(), message);

        } else if ("SMS".equals(canal)) {
            SmsGateway sms =
                    new SmsGateway("https://sms.autoloc.tn");
            sms.send(r.getClient().getTelephone(), message);
        }

        return res;
    }
}
