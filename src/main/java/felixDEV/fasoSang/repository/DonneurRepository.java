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
