package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.CentreCollecte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CentreCollecteRepository extends JpaRepository<CentreCollecte, Long> {
    List<CentreCollecte> findByRegion(String region);
    List<CentreCollecte> findByProvince(String province);
    List<CentreCollecte> findByVille(String ville);
    List<CentreCollecte> findByActifTrue();
}
