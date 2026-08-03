package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonneurRepository extends JpaRepository<Donneur, Long> {

    List<Donneur> findByGroupeSanguin(GroupeSanguin groupeSanguin);

    // CORRECTION: le profil donneur n'a plus le même ID que l'utilisateur
    // (FK utilisateur_id). Ces méthodes permettent de retrouver le donneur
    // à partir de l'utilisateur connecté.
    java.util.Optional<Donneur> findByUtilisateurId(Long utilisateurId);
    java.util.Optional<Donneur> findByUtilisateurEmail(String email);

    // AJOUT (exigence du sujet): classification des donneurs par localité
    List<Donneur> findByCommune(String commune);

    @Query("SELECT d FROM Donneur d WHERE " +
            "(:region IS NULL OR LOWER(d.region) = LOWER(:region)) AND " +
            "(:province IS NULL OR LOWER(d.province) = LOWER(:province)) AND " +
            "(:ville IS NULL OR LOWER(d.ville) = LOWER(:ville)) AND " +
            "(:commune IS NULL OR LOWER(d.commune) = LOWER(:commune))")
    List<Donneur> findByLocalite(
            @Param("region") String region,
            @Param("province") String province,
            @Param("ville") String ville,
            @Param("commune") String commune
    );

    @Query("SELECT d.region, COUNT(d) FROM Donneur d GROUP BY d.region")
    List<Object[]> countByRegion();

    List<Donneur> findByRegion(String region);

    List<Donneur> findByProvince(String province);

    List<Donneur> findByVille(String ville);

    List<Donneur> findByDisponibleTrue();

    @Query("SELECT d FROM Donneur d WHERE d.disponible = true AND " +
            "(d.dernierDon IS NULL OR d.dernierDon <= :dateLimite)")
    List<Donneur> findDonneursDisponiblesPourDon(@Param("dateLimite") LocalDate dateLimite);

    @Query("SELECT d FROM Donneur d WHERE d.groupeSanguin = :groupe AND " +
            "d.disponible = true AND (d.dernierDon IS NULL OR d.dernierDon <= :dateLimite)")
    List<Donneur> findDonneursCompatibles(
            @Param("groupe") GroupeSanguin groupe,
            @Param("dateLimite") LocalDate dateLimite
    );

    long countByDisponibleTrue();

    @Query("SELECT d.groupeSanguin, COUNT(d) FROM Donneur d GROUP BY d.groupeSanguin")
    List<Object[]> countByGroupeSanguin();
}
