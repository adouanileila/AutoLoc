package tn.esprit.adouanileila4cce11.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgence;

    private String nom;          // AJOUT TP

    private String ville;

    private String adresse;

    private String telephone;

    // Une agence peut posséder plusieurs véhicules
    @Builder.Default
    @JsonManagedReference("agence-vehicules")
    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Vehicule> vehicules = new ArrayList<>();

    // Une agence peut avoir plusieurs employés
    @Builder.Default
    @JsonManagedReference("agence-employes")
    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Employe> employes = new ArrayList<>();

    // AJOUT TP : méthode de synchronisation
    public void addVehicule(Vehicule vehicule) {
        vehicules.add(vehicule);
        vehicule.setAgence(this);
    }
}