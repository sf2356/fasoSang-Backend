package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.request.CampagneRequest;
import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.CampagneResponse;
import felixDEV.fasoSang.model.enums.StatutCampagne;
import felixDEV.fasoSang.service.CampagneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/campagnes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CampagneController {

    private final CampagneService campagneService;

    /**
     * Crée une nouvelle campagne
     * POST /api/campagnes
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CampagneResponse>> createCampagne(
            @Valid @RequestBody CampagneRequest request) {

        Long centreId = getCentreIdFromCurrentUser();
        CampagneResponse response = campagneService.createCampagne(centreId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<CampagneResponse>builder()
                        .success(true)
                        .message("Campagne créée avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère toutes les campagnes du centre connecté
     * GET /api/campagnes/centre/me
     */
    @GetMapping("/centre/me")
    public ResponseEntity<ApiResponse<List<CampagneResponse>>> getCampagnesDuCentre() {
        Long centreId = getCentreIdFromCurrentUser();
        List<CampagneResponse> responses = campagneService.getCampagnesByCentre(centreId);

        return ResponseEntity.ok(
                ApiResponse.<List<CampagneResponse>>builder()
                        .success(true)
                        .message("Campagnes récupérées avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les campagnes d'un centre par son ID
     * GET /api/campagnes/centre/{centreId}
     */
    @GetMapping("/centre/{centreId}")
    public ResponseEntity<ApiResponse<List<CampagneResponse>>> getCampagnesByCentre(
            @PathVariable Long centreId) {
        List<CampagneResponse> responses = campagneService.getCampagnesByCentre(centreId);

        return ResponseEntity.ok(
                ApiResponse.<List<CampagneResponse>>builder()
                        .success(true)
                        .message("Campagnes récupérées avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les campagnes par statut
     * GET /api/campagnes/statut/{statut}
     */
    @GetMapping("/statut/{statut}")
    public ResponseEntity<ApiResponse<List<CampagneResponse>>> getCampagnesByStatut(
            @PathVariable StatutCampagne statut) {
        List<CampagneResponse> responses = campagneService.getCampagnesByStatut(statut);

        return ResponseEntity.ok(
                ApiResponse.<List<CampagneResponse>>builder()
                        .success(true)
                        .message("Campagnes récupérées avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les campagnes en cours
     * GET /api/campagnes/en-cours
     */
    @GetMapping("/en-cours")
    public ResponseEntity<ApiResponse<List<CampagneResponse>>> getCampagnesEnCours() {
        List<CampagneResponse> responses = campagneService.getCampagnesEnCours();

        return ResponseEntity.ok(
                ApiResponse.<List<CampagneResponse>>builder()
                        .success(true)
                        .message("Campagnes en cours récupérées avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les campagnes à venir
     * GET /api/campagnes/a-venir
     */
    @GetMapping("/a-venir")
    public ResponseEntity<ApiResponse<List<CampagneResponse>>> getCampagnesAVenir() {
        List<CampagneResponse> responses = campagneService.getCampagnesAVenir();

        return ResponseEntity.ok(
                ApiResponse.<List<CampagneResponse>>builder()
                        .success(true)
                        .message("Campagnes à venir récupérées avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère une campagne par son ID
     * GET /api/campagnes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CampagneResponse>> getCampagneById(
            @PathVariable Long id) {
        CampagneResponse response = campagneService.getCampagneById(id);

        return ResponseEntity.ok(
                ApiResponse.<CampagneResponse>builder()
                        .success(true)
                        .message("Campagne récupérée avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Met à jour une campagne
     * PUT /api/campagnes/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CampagneResponse>> updateCampagne(
            @PathVariable Long id,
            @Valid @RequestBody CampagneRequest request) {
        CampagneResponse response = campagneService.updateCampagne(id, request);

        return ResponseEntity.ok(
                ApiResponse.<CampagneResponse>builder()
                        .success(true)
                        .message("Campagne mise à jour avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Met à jour le statut d'une campagne
     * PATCH /api/campagnes/{id}/statut
     */
    @PatchMapping("/{id}/statut")
    public ResponseEntity<ApiResponse<CampagneResponse>> updateStatut(
            @PathVariable Long id,
            @RequestParam StatutCampagne statut) {
        CampagneResponse response = campagneService.updateStatut(id, statut);

        return ResponseEntity.ok(
                ApiResponse.<CampagneResponse>builder()
                        .success(true)
                        .message("Statut mis à jour avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Supprime une campagne
     * DELETE /api/campagnes/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCampagne(@PathVariable Long id) {
        campagneService.deleteCampagne(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Campagne supprimée avec succès")
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère l'ID du centre à partir de l'utilisateur connecté
     */
    private Long getCentreIdFromCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        // Dans une implémentation réelle, on récupère le centre via un service
        // Pour l'exemple, on retourne un ID factice
        return 1L;
    }
}
