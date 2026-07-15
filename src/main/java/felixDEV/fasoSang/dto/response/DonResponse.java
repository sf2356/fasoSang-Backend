package felixDEV.fasoSang.dto.response;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.StatutDon;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonResponse {
    private Long id;

    // Donneur
    private Long donneurId;
    private String donneurNom;
    private String donneurPrenom;
    private GroupeSanguin groupeSanguin;
    private String donneurEmail;

    // Centre
    private Long centreId;
    private String centreNom;

    // Campagne
    private Long campagneId;
    private String campagneTitre;

    // Don
    private LocalDateTime dateDon;
    private Integer volumeMl;
    private Integer pressionSystolique;
    private Integer pressionDiastolique;
    private Integer pouls;
    private Double temperature;
    private Double tauxHemoglobine;
    private String observations;
    private String effetsSecondaires;
    private StatutDon statut;

    // Validation
    private String validePar;
    private LocalDateTime dateValidation;

    private LocalDateTime dateCreation;
}
