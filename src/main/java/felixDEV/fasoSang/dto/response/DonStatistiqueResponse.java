package felixDEV.fasoSang.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonStatistiqueResponse {
    // Statistiques générales
    private Long totalDons;
    private Long donsCeMois;
    private Long donsCetteSemaine;
    private Long donsAujourdhui;

    // Par statut
    private Long donsRealises;
    private Long donsAnnules;
    private Long donsReportes;
    private Long donsEnAttente;

    // Par groupe sanguin
    private Map<String, Long> donsParGroupeSanguin;

    // Évolution mensuelle
    private List<EvolutionMensuelle> evolutionMensuelle;

    // Dons d'un donneur spécifique
    private Long totalDonsDonneur;
    private LocalDateTime dernierDon;
    private Boolean peutDonner;
    private LocalDateTime prochainDonPossible;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EvolutionMensuelle {
        private Integer annee;
        private Integer mois;
        private Long nombreDons;
    }
}