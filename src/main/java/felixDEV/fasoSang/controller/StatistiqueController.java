package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.StatistiqueResponse;
import felixDEV.fasoSang.service.StatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/statistiques")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    /**
     * Récupère les statistiques globales
     * GET /api/statistiques/globales
     * Accessible par ADMIN et CENTRE
     */
    @GetMapping("/globales")
    @PreAuthorize("hasAnyRole('ADMIN', 'CENTRE')")
    public ResponseEntity<ApiResponse<StatistiqueResponse>> getStatistiquesGlobales() {
        StatistiqueResponse stats = statistiqueService.getStatistiquesGlobales();

        return ResponseEntity.ok(
                ApiResponse.<StatistiqueResponse>builder()
                        .success(true)
                        .message("Statistiques globales récupérées avec succès")
                        .data(stats)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les statistiques d'un centre spécifique
     * GET /api/statistiques/centre/{centreId}
     * Accessible par ADMIN et le centre concerné
     */
    @GetMapping("/centre/{centreId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CENTRE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistiquesCentre(
            @PathVariable Long centreId) {
        Map<String, Object> stats = statistiqueService.getStatistiquesCentre(centreId);

        return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Statistiques du centre récupérées avec succès")
                        .data(stats)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }
}
