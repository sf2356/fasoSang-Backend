package felixDEV.fasoSang.service;

import felixDEV.fasoSang.dto.response.StatistiqueResponse;
import felixDEV.fasoSang.model.enums.NiveauUrgence;
import felixDEV.fasoSang.model.enums.StatutCampagne;
import felixDEV.fasoSang.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
public class StatistiqueService {

    private final DonneurRepository donneurRepository;
    private final DonRepository donRepository;
    private final CampagneRepository campagneRepository;
    private final BesoinUrgentRepository besoinUrgentRepository;
    private final CentreCollecteRepository centreCollecteRepository;

    /**
     * Récupère les statistiques globales
     */
    public StatistiqueResponse getStatistiquesGlobales() {
        // Périodes
        LocalDate now = LocalDate.now();
        LocalDate debutMois = now.withDayOfMonth(1);
        LocalDate debutSemaine = now.minusDays(7);
        LocalDateTime debutMoisDateTime = debutMois.atStartOfDay();
        LocalDateTime debutSemaineDateTime = debutSemaine.atStartOfDay();
        LocalDateTime nowDateTime = LocalDateTime.now();

        // Donneurs
        long totalDonneurs = donneurRepository.count();
        long donneursDisponibles = donneurRepository.countByDisponibleTrue();
        List<Object[]> groupeCounts = donneurRepository.countByGroupeSanguin();
        // AMÉLIORATION: renvoyer les codes lisibles ("A+", "O-"...) plutôt que les noms d'enum
        Map<String, Long> repartitionGroupe = new HashMap<>();
        for (Object[] result : groupeCounts) {
            String cle = result[0] instanceof felixDEV.fasoSang.model.enums.GroupeSanguin g
                    ? g.getCode() : result[0].toString();
            repartitionGroupe.put(cle, (Long) result[1]);
        }

        // Dons
        long totalDons = donRepository.count();
        long donsCeMois = donRepository.countDonsBetween(debutMoisDateTime, nowDateTime);
        long donsCetteSemaine = donRepository.countDonsBetween(debutSemaineDateTime, nowDateTime);

        // Campagnes
        // CORRECTION: utiliser count() côté base plutôt que charger toutes les entités
        long totalCampagnes = campagneRepository.count();
        long campagnesEnCours = campagneRepository.countByStatut(StatutCampagne.EN_COURS);
        long campagnesPlanifiees = campagneRepository.countByStatut(StatutCampagne.PLANIFIEE);
        long campagnesTerminees = campagneRepository.countByStatut(StatutCampagne.TERMINEE);

        // Besoins urgents
        // CORRECTION: le repository attendait un String alors que le champ est un enum
        long besoinsUrgentsActifs = besoinUrgentRepository.countByActifTrue();
        long besoinsUrgentsCritiques = besoinUrgentRepository.countByUrgenceAndActifTrue(NiveauUrgence.CRITIQUE);

        // Centres
        long totalCentres = centreCollecteRepository.count();
        long centresActifs = centreCollecteRepository.findByActifTrue().size();

        return StatistiqueResponse.builder()
                .totalDonneurs(totalDonneurs)
                .donneursDisponibles(donneursDisponibles)
                .repartitionGroupeSanguin(repartitionGroupe)
                .totalDons(totalDons)
                .donsCeMois(donsCeMois)
                .donsCetteSemaine(donsCetteSemaine)
                .totalCampagnes(totalCampagnes)
                .campagnesEnCours(campagnesEnCours)
                .campagnesPlanifiees(campagnesPlanifiees)
                .campagnesTerminees(campagnesTerminees)
                .besoinsUrgentsActifs(besoinsUrgentsActifs)
                .besoinsUrgentsCritiques(besoinsUrgentsCritiques)
                .totalCentres(totalCentres)
                .centresActifs(centresActifs)
                .build();
    }

    /**
     * Récupère les statistiques d'un centre spécifique
     */
    public Map<String, Object> getStatistiquesCentre(Long centreId) {
        Map<String, Object> stats = new HashMap<>();

        LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
        LocalDateTime debutMoisDateTime = debutMois.atStartOfDay();
        LocalDateTime nowDateTime = LocalDateTime.now();

        // Dons du centre
        long donsTotal = donRepository.countByCentreId(centreId);
        long donsCeMois = donRepository.countByCentreIdAndDateDonBetween(centreId, debutMoisDateTime, nowDateTime);

        // Campagnes du centre
        long campagnesTotal = campagneRepository.findByCentreId(centreId).size();
        long campagnesEnCours = campagneRepository.findByCentreIdAndStatut(centreId, StatutCampagne.EN_COURS).size();

        // Besoins urgents du centre
        long urgencesActives = besoinUrgentRepository.findByCentreIdAndActifTrue(centreId).size();

        stats.put("donsTotal", donsTotal);
        stats.put("donsCeMois", donsCeMois);
        stats.put("campagnesTotal", campagnesTotal);
        stats.put("campagnesEnCours", campagnesEnCours);
        stats.put("urgencesActives", urgencesActives);

        return stats;
    }
}
