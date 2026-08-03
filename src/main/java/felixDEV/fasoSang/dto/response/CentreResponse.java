package felixDEV.fasoSang.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * AJOUT: DTO de réponse pour le module "Gestion des centres" (exigé par le sujet),
 * qui n'existait pas dans le projet initial.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CentreResponse {
    private Long id;
    private String nom;
    private String adresse;
    private String telephone;
    private String emailContact;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String region;
    private String province;
    private String ville;
    private Integer capaciteStockage;
    private boolean actif;
}
