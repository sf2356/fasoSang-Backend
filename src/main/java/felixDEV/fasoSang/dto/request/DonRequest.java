package felixDEV.fasoSang.dto.request;

import felixDEV.fasoSang.model.enums.StatutDon;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonRequest {

    @NotNull(message = "L'ID du donneur est obligatoire")
    private Long donneurId;

    private Long campagneId;

    @NotNull(message = "L'ID du centre est obligatoire")
    private Long centreId;

    private LocalDateTime dateDon;

    @Min(value = 200, message = "Le volume minimum est de 200 ml")
    private Integer volumeMl;

    private Integer pressionSystolique;
    private Integer pressionDiastolique;
    private Integer pouls;
    private Double temperature;
    private Double tauxHemoglobine;
    private String observations;
    private String effetsSecondaires;

    private StatutDon statut;
}
