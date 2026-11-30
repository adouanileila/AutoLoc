package tn.esprit.adouanileila4cce11.services.impls;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.adouanileila4cce11.domain.Agence;
import tn.esprit.adouanileila4cce11.domain.CategorieVehicule;
import tn.esprit.adouanileila4cce11.domain.StatutVehicule;
import tn.esprit.adouanileila4cce11.domain.Equipement;
import tn.esprit.adouanileila4cce11.domain.Vehicule;
import tn.esprit.adouanileila4cce11.exception.ResourceNotFoundException;
import tn.esprit.adouanileila4cce11.repository.IAgenceRepository;
import tn.esprit.adouanileila4cce11.repository.IEquipementRepository;
import tn.esprit.adouanileila4cce11.repository.IVehiculeRepository;
import tn.esprit.adouanileila4cce11.services.IVehiculeServices;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.adouanileila4cce11.web.dto.VehiculeResumeDTO;
import tn.esprit.adouanileila4cce11.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class VehiculeServicesImpl implements IVehiculeServices {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository iAgenceRepository;
    private final IEquipementRepository iEquipementRepository;
    private final VehiculeMapper vehiculeMapper;              // AJOUT TP

    // ===================== Méthodes du TP (DTO) =====================

    // Ajouter un véhicule (DTO -> entité -> DTO)
    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        // K6 : l'immatriculation doit être unique
        if (vehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new IllegalArgumentException(
                    "Immatriculation déjà utilisée : " + dto.immatriculation());
        }

        // 1. Convertir le DTO en entité (statut = DISPONIBLE, id ignoré)
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        validateVehicule(vehicule);

        // 2. Charger l'agence et l'associer (méthode de synchronisation)
        Agence agence = iAgenceRepository.findById(dto.agenceId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Agence introuvable : " + dto.agenceId()
                        ));
        agence.addVehicule(vehicule);

        // 3. Enregistrer puis renvoyer le DTO de réponse
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    // Chercher un véhicule par ID (DTO détaillé)
    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        return vehiculeMapper.toDto(getVehicule(id));
    }

    // Afficher tous les véhicules (DTO résumé)
    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findAll());
    }

    // ===================== Étape 6 : Keywords =====================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieEtStatut(CategorieVehicule c, StatutVehicule s) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieAndStatut(c, s));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContenant(String motCle) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    public boolean existeImmatriculation(String immatriculation) {
        return vehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    public long compterParStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIsNull());
    }

    // ===================== Méthodes existantes =====================

    // Modifier un véhicule
    @Override
    public Vehicule update(Long id, Vehicule vehicule) {
        validateVehicule(vehicule);

        if (id == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du véhicule est obligatoire."
            );
        }

        Vehicule existingVehicule = getVehicule(id);
        vehicule.setIdVehicule(existingVehicule.getIdVehicule());

        return vehiculeRepository.save(vehicule);
    }

    // Supprimer un véhicule
    @Override
    public void deleteById(Long id) {
        Vehicule vehicule = getVehicule(id);
        vehiculeRepository.delete(vehicule);
    }

    // Affecter un véhicule à une agence
    @Override
    public Vehicule assignToAgence(Long idVehicule, Long idAgence) {

        Vehicule vehicule = getVehicule(idVehicule);

        Agence agence = iAgenceRepository.findById(idAgence)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Agence introuvable : " + idAgence
                        ));

        vehicule.setAgence(agence);

        return vehiculeRepository.save(vehicule);
    }

    // Désaffecter un véhicule de son agence
    @Override
    public Vehicule desaffecterVehiculeAgence(Long idVehicule) {

        Vehicule vehicule = getVehicule(idVehicule);

        vehicule.setAgence(null);

        return vehiculeRepository.save(vehicule);
    }

    // Affecter un équipement à un véhicule
    @Override
    public Vehicule assignEquipementToVehicule(
            Long idVehicule, Long idEquipement) {

        Vehicule vehicule = getVehicule(idVehicule);

        Equipement equipement = iEquipementRepository.findById(idEquipement)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement introuvable : " + idEquipement
                        ));

        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule);

        return vehiculeRepository.save(vehicule);
    }

    // Désaffecter un équipement d'un véhicule
    @Override
    public Vehicule desaffecterEquipement(
            Long idVehicule, Long idEquipement) {

        Vehicule vehicule = getVehicule(idVehicule);

        Equipement equipement = iEquipementRepository.findById(idEquipement)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement introuvable : " + idEquipement
                        ));

        vehicule.getEquipements().remove(equipement);
        equipement.getVehicules().remove(vehicule);

        return vehiculeRepository.save(vehicule);
    }

    // Ajouter un véhicule avec ses équipements et l'affecter à une agence
    @Override
    @Transactional
    public Vehicule addandAssignToAgence(
            Vehicule vehicule, Long idAgence) {

        validateVehicule(vehicule);

        if (vehicule.getIdVehicule() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau véhicule ne doit pas avoir d'identifiant."
            );
        }

        // Rechercher l'agence
        Agence agence = iAgenceRepository.findById(idAgence)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Agence introuvable : " + idAgence
                        ));

        // Affecter l'agence au véhicule
        vehicule.setAgence(agence);

        // Récupérer les équipements envoyés
        Set<Equipement> equipements = vehicule.getEquipements();

        // Enregistrer le véhicule sans ses équipements
        vehicule.setEquipements(new HashSet<>());
        Vehicule savedVehicule = vehiculeRepository.save(vehicule);

        // Enregistrer ou récupérer les équipements
        if (equipements != null) {
            for (Equipement equipement : equipements) {

                Equipement savedEquipement;

                if (equipement.getIdEquipement() == null) {
                    savedEquipement = iEquipementRepository.save(equipement);
                } else {
                    savedEquipement = iEquipementRepository
                            .findById(equipement.getIdEquipement())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Equipement introuvable : "
                                                    + equipement.getIdEquipement()
                                    ));
                }

                // Créer l'association
                savedVehicule.getEquipements().add(savedEquipement);
            }
        }

        // Sauvegarder les associations véhicule-équipements
        return vehiculeRepository.save(savedVehicule);
    }

    // ===================== Méthodes privées =====================

    // AJOUT TP : charger l'entité (utilisé en interne à la place de findById)
    private Vehicule getVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Véhicule introuvable : " + id
                        ));
    }

    // Validation des informations du véhicule
    private void validateVehicule(Vehicule vehicule) {

        if (vehicule == null) {
            throw new IllegalArgumentException(
                    "Le véhicule est obligatoire."
            );
        }

        if (vehicule.getImmatriculation() == null
                || vehicule.getImmatriculation().isBlank()) {
            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire."
            );
        }

        if (vehicule.getMarque() == null
                || vehicule.getMarque().isBlank()) {
            throw new IllegalArgumentException("La marque est obligatoire.");
        }

        if (vehicule.getModele() == null
                || vehicule.getModele().isBlank()) {
            throw new IllegalArgumentException("Le modèle est obligatoire.");
        }

        if (vehicule.getTarifJournalier() == null
                || vehicule.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le tarif journalier doit être positif ou nul."
            );
        }

        if (vehicule.getCategorie() == null) {
            throw new IllegalArgumentException("La catégorie est obligatoire.");
        }

        if (vehicule.getStatut() == null) {
            throw new IllegalArgumentException("Le statut est obligatoire.");
        }
    }
}