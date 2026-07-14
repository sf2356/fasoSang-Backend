package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.Campagne;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.model.Utilisateur;
import felixDEV.fasoSang.model.enums.StatutCampagne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CampagneRepository extends JpaRepository<Campagne, Integer> {


    // Recherche par centre
    List<Campagne> findByCentre(CentreCollecte centre);
    List<Campagne> findByCentreId(Long centreId);

    // Recherche par statut
    List<Campagne> findByStatut(StatutCampagne statut);

    //Rechercher une campagne par son ID
    Optional<Campagne> findById(Long id);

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
