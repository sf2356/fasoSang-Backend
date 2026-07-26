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

// CORRECTION: l'ID de l'entité BesoinUrgent est de type Long, pas Integer.
// La redéclaration manuelle de findById(Long) devient inutile.
@Repository
public interface BesoinUrgentRepository extends JpaRepository<BesoinUrgent, Long> {

    // Besoins urgents actifs
    List<BesoinUrgent> findByActifTrue();
    List<BesoinUrgent> findByActifTrueOrderByUrgenceDesc();

    // Par centre
    List<BesoinUrgent> findByCentreIdAndActifTrue(Long centreId);

    // Par groupe sanguin
    List<BesoinUrgent> findByGroupeSanguinAndActifTrue(GroupeSanguin groupeSanguin);

    // Besoins urgents expirés
    List<BesoinUrgent> findByDateExpirationBeforeAndActifTrue(LocalDateTime date);

    // CORRECTION: le champ "urgence" est de type NiveauUrgence (enum), pas String.
    List<BesoinUrgent> findByUrgenceAndActifTrue(felixDEV.fasoSang.model.enums.NiveauUrgence urgence);

    long countByActifTrue();
    long countByUrgenceAndActifTrue(felixDEV.fasoSang.model.enums.NiveauUrgence urgence);

    // Désactiver les besoins expirés
    @Modifying
    @Transactional
    @Query("UPDATE BesoinUrgent b SET b.actif = false WHERE b.dateExpiration < :now AND b.actif = true")
    int desactiverBesoinsExpires(@Param("now") LocalDateTime now);
}
