package tn.esprit.adouanileila4cce11.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.adouanileila4cce11.domain.CategorieVehicule;
import tn.esprit.adouanileila4cce11.domain.StatutVehicule;
import tn.esprit.adouanileila4cce11.domain.Vehicule;
import tn.esprit.adouanileila4cce11.services.IVehiculeServices;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/vehicules")          // MODIFIÉ TP (avant : "/vehicules")
@RequiredArgsConstructor
public class VehiculeRestController {

    private final IVehiculeServices vehiculeServices;

    // ===================== Méthodes du TP (DTO) =====================

    // Ajouter un véhicule -> 201 (Created)
    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeServices.create(dto));
    }

    // Récupérer un véhicule par ID (DTO détaillé)
    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeServices.findById(id);
    }

    // Afficher tous les véhicules (DTO résumé)
    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeServices.findAll();
    }

    // ===================== Étape 6 : Keywords =====================

    @GetMapping("/recherche/marque/{marque}")                                  // K1
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeServices.findByMarque(marque);
    }

    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")            // K2
    public List<VehiculeResumeDTO> findByCategorieEtStatut(@PathVariable CategorieVehicule categorie,
                                                           @PathVariable StatutVehicule statut) {
        return vehiculeServices.findByCategorieEtStatut(categorie, statut);
    }

    @GetMapping("/recherche/tarif/{min}/{max}")                                // K3
    public List<VehiculeResumeDTO> findByTarif(@PathVariable BigDecimal min,
                                               @PathVariable BigDecimal max) {
        return vehiculeServices.findByTarifEntre(min, max);
    }

    @GetMapping("/recherche/modele/{motCle}")                                  // K4
    public List<VehiculeResumeDTO> findByModele(@PathVariable String motCle) {
        return vehiculeServices.findByModeleContenant(motCle);
    }

    @GetMapping("/recherche/categories/{categories}")                          // K5 (ex. SUV,CITADINE)
    public List<VehiculeResumeDTO> findByCategories(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeServices.findByCategories(categories);
    }

    @GetMapping("/recherche/existe/{immatriculation}")                         // K6
    public boolean existe(@PathVariable String immatriculation) {
        return vehiculeServices.existeImmatriculation(immatriculation);
    }

    @GetMapping("/recherche/count/{statut}")                                   // K7
    public long compterParStatut(@PathVariable StatutVehicule statut) {
        return vehiculeServices.compterParStatut(statut);
    }

    @GetMapping("/recherche/top3-moins-chers")                                 // K8
    public List<VehiculeResumeDTO> top3MoinsChers() {
        return vehiculeServices.findTop3MoinsChers();
    }

    @GetMapping("/recherche/agence/{agenceId}")                                // K9
    public List<VehiculeResumeDTO> findByAgence(@PathVariable Long agenceId) {
        return vehiculeServices.findByAgence(agenceId);
    }

    @GetMapping("/recherche/sans-agence")                                      // K10
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeServices.findSansAgence();
    }

    // ===================== Méthodes existantes =====================

    // Modifier un véhicule
    @PutMapping("/update/{idVehicule}")
    public Vehicule update(
            @PathVariable Long idVehicule,
            @RequestBody Vehicule vehicule) {
        return vehiculeServices.update(idVehicule, vehicule);
    }

    // Supprimer un véhicule
    @DeleteMapping("/delete/{idVehicule}")
    public void delete(@PathVariable Long idVehicule) {
        vehiculeServices.deleteById(idVehicule);
    }

    // Affecter un véhicule à une agence
    @PutMapping("/{idVehicule}/{idAgence}")
    public Vehicule assignToAgence(
            @PathVariable Long idVehicule,
            @PathVariable Long idAgence) {
        return vehiculeServices.assignToAgence(idVehicule, idAgence);
    }

    // Affecter un équipement à un véhicule
    @PutMapping("/assignEquipement/{idVehicule}/{idEquipement}")
    public Vehicule assignEquipementToVehicule(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {
        return vehiculeServices.assignEquipementToVehicule(
                idVehicule, idEquipement
        );
    }

    // Désaffecter un équipement d'un véhicule
    @DeleteMapping("/desaffecterEquipement/{idVehicule}/{idEquipement}")
    public Vehicule desaffecterEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {
        return vehiculeServices.desaffecterEquipement(
                idVehicule, idEquipement
        );
    }

    // Désaffecter un véhicule de son agence
    @DeleteMapping("/desaffecterAgence/{idVehicule}")
    public Vehicule desaffecterVehiculeAgence(
            @PathVariable Long idVehicule) {
        return vehiculeServices.desaffecterVehiculeAgence(idVehicule);
    }

    // Ajouter un véhicule avec ses équipements et l'affecter à une agence
    @PostMapping("/addandAssignToAgence/{idAgence}")
    public Vehicule addandAssignToAgence(
            @RequestBody Vehicule vehicule,
            @PathVariable Long idAgence) {
        return vehiculeServices.addandAssignToAgence(vehicule, idAgence);
    }
}