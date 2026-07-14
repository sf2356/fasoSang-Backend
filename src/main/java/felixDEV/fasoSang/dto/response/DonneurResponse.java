package felixDEV.fasoSang.dto.response;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonneurResponse {
    private Long id;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private GroupeSanguin groupeSanguin;
    private BigDecimal poids;
    private Integer age;
    private LocalDate dateNaissance;
    private boolean disponible;
    private LocalDate dernierDon;
    private LocalDate prochainDon;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String adresse;
    private String region;
    private String province;
    private String ville;
    private String commune;
}
