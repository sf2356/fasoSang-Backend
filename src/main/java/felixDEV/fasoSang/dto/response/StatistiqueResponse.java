package felixDEV.fasoSang.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatistiqueResponse {
    // Donneurs
    private Long totalDonneurs;
    private Long donneursDisponibles;
    private Map<String, Long> repartitionGroupeSanguin;

    // Dons
    private Long totalDons;
    private Long donsCeMois;
    private Long donsCetteSemaine;

    // Campagnes
    private Long totalCampagnes;
    private Long campagnesEnCours;
    private Long campagnesPlanifiees;
    private Long campagnesTerminees;

    // Urgences
    private Long besoinsUrgentsActifs;
    private Long besoinsUrgentsCritiques;

    // Centres
    private Long totalCentres;
    private Long centresActifs;
}
