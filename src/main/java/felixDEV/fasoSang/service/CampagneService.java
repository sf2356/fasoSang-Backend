package felixDEV.fasoSang.service;
import felixDEV.fasoSang.dto.request.CampagneRequest;
import felixDEV.fasoSang.dto.response.CampagneResponse;
import felixDEV.fasoSang.exception.ResourceNotFoundException;
import felixDEV.fasoSang.model.Campagne;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.model.enums.StatutCampagne;
import felixDEV.fasoSang.repository.CampagneRepository;
import felixDEV.fasoSang.repository.CentreCollecteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
public class CampagneService {

    private final CampagneRepository campagneRepository;
    private final CentreCollecteRepository centreCollecteRepository;
    private final felixDEV.fasoSang.repository.DonRepository donRepository;
    private final felixDEV.fasoSang.repository.DonneurRepository donneurRepository;
    private final NotificationService notificationService;

    /**
     * AJOUT (exigence du sujet "Rappels de campagnes"): envoie un rappel
     * (notification + email) aux donneurs éligibles pour une campagne.
     * Le service NotificationService.notifierRappelCampagne existait mais
     * n'était appelé nulle part — les rappels étaient donc impossibles.
     * @return nombre de donneurs notifiés
     */
    @Transactional
    public int envoyerRappel(Long campagneId) {
        Campagne campagne = campagneRepository.findById(campagneId)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne non trouvée avec l'ID: " + campagneId));

        if (campagne.getStatut() == StatutCampagne.TERMINEE || campagne.getStatut() == StatutCampagne.ANNULEE) {
            throw new IllegalStateException("Impossible d'envoyer un rappel pour une campagne " +
                    campagne.getStatut().getLabel());
        }

        // Donneurs éligibles au don (disponibles et hors délai de 3 mois)
        List<felixDEV.fasoSang.model.Donneur> donneurs =
                donneurRepository.findDonneursDisponiblesPourDon(java.time.LocalDate.now().minusMonths(3));

        if (!donneurs.isEmpty()) {
            notificationService.notifierRappelCampagne(donneurs, campagne);
        }
        return donneurs.size();
    }

    /**
     * Crée une nouvelle campagne
     */
    @Transactional
    public CampagneResponse createCampagne(Long centreId, CampagneRequest request) {
        // Vérifier que le centre existe
        CentreCollecte centre = centreCollecteRepository.findById(centreId)
                .orElseThrow(() -> new ResourceNotFoundException("Centre non trouvé avec l'ID: " + centreId));

        // Créer la campagne
        Campagne campagne = Campagne.builder()
                .centre(centre)
                .titre(request.getTitre())
                .description(request.getDescription())
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .lieu(request.getLieu())
                .objectif(request.getObjectif())
                .statut(request.getStatut() != null ? request.getStatut() : StatutCampagne.PLANIFIEE)
                .dateCreation(LocalDateTime.now())
                .build();

        campagne = campagneRepository.save(campagne);
        return mapToResponse(campagne);
    }

    /**
     * Récupère toutes les campagnes d'un centre
     */
    public List<CampagneResponse> getCampagnesByCentre(Long centreId) {
        return campagneRepository.findByCentreId(centreId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    /**
     * Récupère toutes les campagnes
     */
    public List<CampagneResponse> getAllCampagnes() {
        return campagneRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère toutes les campagnes par statut
     */
    public List<CampagneResponse> getCampagnesByStatut(StatutCampagne statut) {
        return campagneRepository.findByStatut(statut).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les campagnes en cours
     */
    public List<CampagneResponse> getCampagnesEnCours() {
        LocalDateTime now = LocalDateTime.now();
        return campagneRepository.findByStatutAndDateDebutBeforeAndDateFinAfter(
                        StatutCampagne.EN_COURS, now, now
                ).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les campagnes à venir
     */
    public List<CampagneResponse> getCampagnesAVenir() {
        LocalDateTime now = LocalDateTime.now();
        return campagneRepository.findByDateDebutAfterAndStatut(now, StatutCampagne.PLANIFIEE)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère une campagne par son ID
     */
    public CampagneResponse getCampagneById(Long id) {
        Campagne campagne = campagneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne non trouvée avec l'ID: " + id));
        return mapToResponse(campagne);
    }

    /**
     * Met à jour une campagne
     */
    @Transactional
    public CampagneResponse updateCampagne(Long id, CampagneRequest request) {
        Campagne campagne = campagneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne non trouvée avec l'ID: " + id));

        campagne.setTitre(request.getTitre());
        campagne.setDescription(request.getDescription());
        campagne.setDateDebut(request.getDateDebut());
        campagne.setDateFin(request.getDateFin());
        campagne.setLieu(request.getLieu());
        campagne.setObjectif(request.getObjectif());

        if (request.getStatut() != null) {
            campagne.setStatut(request.getStatut());
        }

        campagne = campagneRepository.save(campagne);
        return mapToResponse(campagne);
    }

    /**
     * Met à jour le statut d'une campagne
     */
    @Transactional
    public CampagneResponse updateStatut(Long id, StatutCampagne statut) {
        Campagne campagne = campagneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne non trouvée avec l'ID: " + id));

        // Si la campagne passe en cours, vérifier les dates
        if (statut == StatutCampagne.EN_COURS) {
            LocalDateTime now = LocalDateTime.now();
            if (campagne.getDateDebut().isAfter(now)) {
                throw new IllegalStateException("La campagne ne peut pas commencer avant sa date de début");
            }
        }

        campagne.setStatut(statut);
        campagne = campagneRepository.save(campagne);
        return mapToResponse(campagne);
    }

    /**
     * Supprime une campagne
     */
    @Transactional
    public void deleteCampagne(Long id) {
        Campagne campagne = campagneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campagne non trouvée avec l'ID: " + id));
        campagneRepository.delete(campagne);
    }

    /**
     * Compte le nombre total de campagnes
     */
    public long countCampagnes() {
        return campagneRepository.count();
    }

    /**
     * Compte le nombre de campagnes par statut
     */
    public long countCampagnesByStatut(StatutCampagne statut) {
        return campagneRepository.countByStatut(statut);
    }

    /**
     * Convertit une Campagne en CampagneResponse
     */
    private CampagneResponse mapToResponse(Campagne campagne) {
        return CampagneResponse.builder()
                .id(campagne.getId())
                .centreId(campagne.getCentre().getId())
                .centreNom(campagne.getCentre().getNom())
                .titre(campagne.getTitre())
                .description(campagne.getDescription())
                .dateDebut(campagne.getDateDebut())
                .dateFin(campagne.getDateFin())
                .lieu(campagne.getLieu())
                .objectif(campagne.getObjectif())
                // CORRECTION: donneursEnregistres n'était jamais renseigné dans la réponse
                .donneursEnregistres((int) donRepository.countByCampagneId(campagne.getId()))
                .statut(campagne.getStatut())
                .dateCreation(campagne.getDateCreation())
                .build();
    }
}