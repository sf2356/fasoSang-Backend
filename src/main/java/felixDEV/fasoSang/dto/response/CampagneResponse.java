package felixDEV.fasoSang.dto.response;

import felixDEV.fasoSang.model.enums.StatutCampagne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampagneResponse {
    private Long id;
    private Long centreId;
    private String centreNom;
    private String titre;
    private String description;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String lieu;
    private Integer objectif;
    private Integer donneursEnregistres;
    private StatutCampagne statut;
    private LocalDateTime dateCreation;
}
