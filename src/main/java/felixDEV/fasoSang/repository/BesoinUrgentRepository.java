package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.BesoinUrgent;
import felixDEV.fasoSang.model.Campagne;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BesoinUrgentRepository extends JpaRepository<BesoinUrgent, Integer> {

    // Besoins urgents actifs
    List<BesoinUrgent> findByActifTrue();
    List<BesoinUrgent> findByActifTrueOrderByUrgenceDesc();

    //Recuperer un Besoin par son ID
    Optional<BesoinUrgent> findById(Long id);


    // Par centre
    List<BesoinUrgent> findByCentreIdAndActifTrue(Long centreId);

    // Par groupe sanguin
    List<BesoinUrgent> findByGroupeSanguinAndActifTrue(GroupeSanguin groupeSanguin);

    // Besoins urgents expirés
    List<BesoinUrgent> findByDateExpirationBeforeAndActifTrue(LocalDateTime date);

    // Besoins urgents par niveau
    List<BesoinUrgent> findByUrgenceAndActifTrue(String urgence);

    // Désactiver les besoins expirés
    @Modifying
    @Transactional
    @Query("UPDATE BesoinUrgent b SET b.actif = false WHERE b.dateExpiration < :now AND b.actif = true")
    int desactiverBesoinsExpires(@Param("now") LocalDateTime now);
}
