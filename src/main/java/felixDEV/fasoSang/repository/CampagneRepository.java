package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.Campagne;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.model.Utilisateur;
import felixDEV.fasoSang.model.enums.StatutCampagne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// CORRECTION: l'ID de l'entité Campagne est de type Long, pas Integer.
public interface CampagneRepository extends JpaRepository<Campagne, Long> {


    // Recherche par centre
    List<Campagne> findByCentre(CentreCollecte centre);
    List<Campagne> findByCentreId(Long centreId);

    // Recherche par statut
    List<Campagne> findByStatut(StatutCampagne statut);

    // CORRECTION: méthode utilisée par StatistiqueService mais jamais déclarée (erreur de compilation)
    List<Campagne> findByCentreIdAndStatut(Long centreId, StatutCampagne statut);

    long countByStatut(StatutCampagne statut);

    // Recherche par date
    List<Campagne> findByDateDebutAfter(LocalDateTime date);
    List<Campagne> findByDateFinBefore(LocalDateTime date);

    // Campagnes en cours (entre dateDebut et dateFin)
    List<Campagne> findByStatutAndDateDebutBeforeAndDateFinAfter(
            StatutCampagne statut,
            LocalDateTime debut,
            LocalDateTime fin
    );

    // Campagnes à venir (dateDebut après maintenant)
    List<Campagne> findByDateDebutAfterAndStatut(LocalDateTime date, StatutCampagne statut);

    // Campagnes terminées (dateFin avant maintenant)
    List<Campagne> findByDateFinBeforeAndStatut(LocalDateTime date, StatutCampagne statut);
}
