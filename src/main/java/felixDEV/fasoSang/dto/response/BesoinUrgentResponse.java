package felixDEV.fasoSang.dto.response;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.NiveauUrgence;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BesoinUrgentResponse {
    private Long id;
    private Long centreId;
    private String centreNom;
    private GroupeSanguin groupeSanguin;
    private Integer quantiteNecessaire;
    private Integer quantiteCollectee;
    private NiveauUrgence urgence;
    private String description;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private boolean actif;
}
