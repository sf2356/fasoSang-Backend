package felixDEV.fasoSang.service;

import felixDEV.fasoSang.dto.request.BesoinUrgentRequest;
import felixDEV.fasoSang.dto.response.BesoinUrgentResponse;
import felixDEV.fasoSang.exception.ResourceNotFoundException;
import felixDEV.fasoSang.model.BesoinUrgent;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.NiveauUrgence;
import felixDEV.fasoSang.repository.BesoinUrgentRepository;
import felixDEV.fasoSang.repository.CentreCollecteRepository;
import felixDEV.fasoSang.repository.DonneurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
public class BesoinUrgentService {

    private final BesoinUrgentRepository besoinUrgentRepository;
    private final CentreCollecteRepository centreCollecteRepository;
    private final DonneurRepository donneurRepository;
    private final NotificationService notificationService;

    /**
     * Crée un besoin urgent
     */
    @Transactional
    public BesoinUrgentResponse createBesoinUrgent(Long centreId, BesoinUrgentRequest request) {
        CentreCollecte centre = centreCollecteRepository.findById(centreId)
                .orElseThrow(() -> new ResourceNotFoundException("Centre non trouvé avec l'ID: " + centreId));

        BesoinUrgent besoinUrgent = BesoinUrgent.builder()
                .centre(centre)
                .groupeSanguin(request.getGroupeSanguin())
                .quantiteNecessaire(request.getQuantiteNecessaire())
                .urgence(request.getUrgence() != null ? request.getUrgence() : NiveauUrgence.NORMAL)
                .description(request.getDescription())
                .dateExpiration(request.getDateExpiration())
                .dateCreation(LocalDateTime.now())
                .actif(true)
                .build();

        besoinUrgent = besoinUrgentRepository.save(besoinUrgent);

        // Notifier les donneurs compatibles
        notifierDonneursCompatibles(besoinUrgent);

        return mapToResponse(besoinUrgent);
    }

    /**
     * Notifie les donneurs compatibles pour un besoin urgent
     */
    private void notifierDonneursCompatibles(BesoinUrgent besoinUrgent) {
        List<Donneur> donneursCompatibles = donneurRepository.findDonneursCompatibles(
                besoinUrgent.getGroupeSanguin(),
                LocalDate.from(LocalDateTime.now().minusMonths(3))
        );

        if (!donneursCompatibles.isEmpty()) {
            notificationService.notifierDonneursCompatibles(donneursCompatibles, besoinUrgent);
        }
    }

    /**
     * Récupère tous les besoins urgents actifs
     */
    public List<BesoinUrgentResponse> getBesoinsUrgentsActifs() {
        return besoinUrgentRepository.findByActifTrueOrderByUrgenceDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les besoins urgents d'un centre
     */
    public List<BesoinUrgentResponse> getBesoinsUrgentsByCentre(Long centreId) {
        return besoinUrgentRepository.findByCentreIdAndActifTrue(centreId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les besoins urgents par groupe sanguin
     */
    public List<BesoinUrgentResponse> getBesoinsUrgentsByGroupe(GroupeSanguin groupeSanguin) {
        return besoinUrgentRepository.findByGroupeSanguinAndActifTrue(groupeSanguin).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère un besoin urgent par son ID
     */
    public BesoinUrgentResponse getBesoinUrgentById(Long id) {
        BesoinUrgent besoinUrgent = besoinUrgentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Besoin urgent non trouvé avec l'ID: " + id));
        return mapToResponse(besoinUrgent);
    }

    /**
     * Désactive un besoin urgent
     */
    @Transactional
    public BesoinUrgentResponse desactiverBesoinUrgent(Long id) {
        BesoinUrgent besoinUrgent = besoinUrgentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Besoin urgent non trouvé avec l'ID: " + id));

        besoinUrgent.setActif(false);
        besoinUrgent = besoinUrgentRepository.save(besoinUrgent);
        return mapToResponse(besoinUrgent);
    }

    /**
     * Tâche planifiée : désactive automatiquement les besoins urgents expirés
     * S'exécute toutes les heures
     */
    @Scheduled(cron = "0 0 * * * *") // Toutes les heures
    @Transactional
    public void desactiverBesoinsExpires() {
        int count = besoinUrgentRepository.desactiverBesoinsExpires(LocalDateTime.now());
        if (count > 0) {
            System.out.println("✅ " + count + " besoin(s) urgent(s) expiré(s) désactivé(s) automatiquement");
        }
    }

    /**
     * Compte le nombre de besoins urgents actifs
     */
    public long countBesoinsUrgentsActifs() {
        return besoinUrgentRepository.countByActifTrue();
    }

    /**
     * Convertit un BesoinUrgent en BesoinUrgentResponse
     */
    private BesoinUrgentResponse mapToResponse(BesoinUrgent besoinUrgent) {
        return BesoinUrgentResponse.builder()
                .id(besoinUrgent.getId())
                .centreId(besoinUrgent.getCentre().getId())
                .centreNom(besoinUrgent.getCentre().getNom())
                .groupeSanguin(besoinUrgent.getGroupeSanguin())
                .quantiteNecessaire(besoinUrgent.getQuantiteNecessaire())
                .urgence(besoinUrgent.getUrgence())
                .description(besoinUrgent.getDescription())
                .dateCreation(besoinUrgent.getDateCreation())
                .dateExpiration(besoinUrgent.getDateExpiration())
                .actif(besoinUrgent.isActif())
                .build();
    }
}
