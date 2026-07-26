package felixDEV.fasoSang.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * AJOUT: DTO de mise à jour d'un centre de collecte (module "Gestion des centres").
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CentreRequest {

    @NotBlank(message = "Le nom du centre est obligatoire")
    private String nom;

    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;

    private String telephone;
    private String emailContact;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String region;
    private String province;
    private String ville;
    private Integer capaciteStockage;
}
