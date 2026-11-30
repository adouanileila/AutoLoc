package tn.esprit.adouanileila4cce11.services;

import tn.esprit.adouanileila4cce11.domain.CategorieVehicule;
import tn.esprit.adouanileila4cce11.domain.StatutVehicule;
import tn.esprit.adouanileila4cce11.domain.Vehicule;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeServices {

    // ===== TP : DTO =====
    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    // ===== TP : Keywords (étape 6) =====
    List<VehiculeResumeDTO> findByMarque(String marque);                                  // K1

    List<VehiculeResumeDTO> findByCategorieEtStatut(CategorieVehicule c, StatutVehicule s); // K2

    List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max);            // K3

    List<VehiculeResumeDTO> findByModeleContenant(String motCle);                        // K4

    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);        // K5

    boolean existeImmatriculation(String immatriculation);                               // K6

    long compterParStatut(StatutVehicule statut);                                        // K7

    List<VehiculeResumeDTO> findTop3MoinsChers();                                        // K8

    List<VehiculeResumeDTO> findByAgence(Long agenceId);                                 // K9

    List<VehiculeResumeDTO> findSansAgence();                                            // K10

    // ===== Méthodes existantes =====
    Vehicule update(Long id, Vehicule vehicule);

    void deleteById(Long id);

    Vehicule assignToAgence(Long idVehicule, Long idAgence);

    Vehicule assignEquipementToVehicule(Long idVehicule, Long idEquipement);

    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);

    Vehicule desaffecterVehiculeAgence(Long idVehicule);

    Vehicule addandAssignToAgence(Vehicule vehicule, Long idAgence);
}