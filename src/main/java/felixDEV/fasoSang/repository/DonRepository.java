package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.Don;
import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.enums.StatutDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DonRepository extends JpaRepository<Don, Long> {

    // ====== Recherche par donneur ======

    /**
     * Récupère tous les dons d'un donneur
     */
    List<Don> findByDonneur(Donneur donneur);

    /**
     * Récupère tous les dons d'un donneur par son ID
     */
    List<Don> findByDonneurId(Long donneurId);

    /**
     * Récupère les dons d'un donneur par statut
     */
    List<Don> findByDonneurIdAndStatut(Long donneurId, StatutDon statut);

    // ====== Recherche par centre ======

    /**
     * Récupère tous les dons d'un centre
     */
    List<Don> findByCentreId(Long centreId);

    /**
     * Récupère les dons d'un centre par statut
     */
    List<Don> findByCentreIdAndStatut(Long centreId, StatutDon statut);

    // ====== Recherche par campagne ======

    /**
     * Récupère tous les dons d'une campagne
     */
    List<Don> findByCampagneId(Long campagneId);

    // ====== Recherche par date ======

    /**
     * Récupère les dons entre deux dates
     */
    List<Don> findByDateDonBetween(LocalDateTime debut, LocalDateTime fin);

    /**
     * Récupère les dons d'un centre entre deux dates
     */
    List<Don> findByCentreIdAndDateDonBetween(Long centreId, LocalDateTime debut, LocalDateTime fin);

    /**
     * Récupère les dons d'un donneur entre deux dates
     */
    List<Don> findByDonneurIdAndDateDonBetween(Long donneurId, LocalDateTime debut, LocalDateTime fin);

    // ====== Statistiques ======

    /**
     * Compte le nombre total de dons
     */
    long countByStatut(StatutDon statut);

    /**
     * Compte les dons d'un centre
     */
    long countByCentreId(Long centreId);

    /**
     * Compte les dons d'un centre par statut
     */
    long countByCentreIdAndStatut(Long centreId, StatutDon statut);

    /**
     * Compte les dons d'un donneur
     */
    long countByDonneurId(Long donneurId);

    /**
     * AJOUT: compte les dons d'une campagne (pour CampagneResponse.donneursEnregistres)
     */
    long countByCampagneId(Long campagneId);

    /**
     * Compte les dons d'un donneur par statut
     */
    long countByDonneurIdAndStatut(Long donneurId, StatutDon statut);

    /**
     * Compte les dons entre deux dates
     */
    @Query("SELECT COUNT(d) FROM Don d WHERE d.dateDon BETWEEN :debut AND :fin AND d.statut = 'REALISE'")
    long countDonsBetween(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    /**
     * Compte les dons d'un centre entre deux dates
     */
    @Query("SELECT COUNT(d) FROM Don d WHERE d.centre.id = :centreId AND d.dateDon BETWEEN :debut AND :fin AND d.statut = 'REALISE'")
    long countByCentreIdAndDateDonBetween(
            @Param("centreId") Long centreId,
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin);

    /**
     * Compte les dons par groupe sanguin
     */
    @Query("SELECT d.donneur.groupeSanguin, COUNT(d) FROM Don d WHERE d.statut = 'REALISE' GROUP BY d.donneur.groupeSanguin")
    List<Object[]> countDonsByGroupeSanguin();

    /**
     * Compte les dons par mois (pour les statistiques annuelles)
     */
    @Query("SELECT YEAR(d.dateDon), MONTH(d.dateDon), COUNT(d) FROM Don d WHERE d.statut = 'REALISE' GROUP BY YEAR(d.dateDon), MONTH(d.dateDon) ORDER BY YEAR(d.dateDon), MONTH(d.dateDon)")
    List<Object[]> countDonsByMonth();

    /**
     * Récupère le dernier don d'un donneur
     */
    @Query("SELECT d FROM Don d WHERE d.donneur.id = :donneurId AND d.statut = 'REALISE' ORDER BY d.dateDon DESC")
    List<Don> findLastDonByDonneurId(@Param("donneurId") Long donneurId);

    /**
     * Vérifie si un donneur peut donner (au moins 3 mois depuis le dernier don)
     */
    @Query("SELECT COUNT(d) FROM Don d WHERE d.donneur.id = :donneurId AND d.statut = 'REALISE' AND d.dateDon >= :dateLimite")
    long countDonsDepuis(@Param("donneurId") Long donneurId, @Param("dateLimite") LocalDateTime dateLimite);
}