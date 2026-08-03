
package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.request.BesoinUrgentRequest;
import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.BesoinUrgentResponse;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.service.BesoinUrgentService;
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
@RequestMapping("/besoins-urgents")
@RequiredArgsConstructor
public class BesoinUrgentController {

    private final BesoinUrgentService besoinUrgentService;
    private final felixDEV.fasoSang.service.CentreCollecteService centreCollecteService;

    /**
     * Crée un besoin urgent
     * POST /api/besoins-urgents
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BesoinUrgentResponse>> createBesoinUrgent(
            @Valid @RequestBody BesoinUrgentRequest request) {

        Long centreId = getCentreIdFromCurrentUser();
        BesoinUrgentResponse response = besoinUrgentService.createBesoinUrgent(centreId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<BesoinUrgentResponse>builder()
                        .success(true)
                        .message("Besoin urgent créé avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère tous les besoins urgents actifs
     * GET /api/besoins-urgents/actifs
     */
    @GetMapping("/actifs")
    public ResponseEntity<ApiResponse<List<BesoinUrgentResponse>>> getBesoinsUrgentsActifs() {
        List<BesoinUrgentResponse> responses = besoinUrgentService.getBesoinsUrgentsActifs();

        return ResponseEntity.ok(
                ApiResponse.<List<BesoinUrgentResponse>>builder()
                        .success(true)
                        .message("Besoins urgents actifs récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les besoins urgents du centre connecté
     * GET /api/besoins-urgents/centre/me
     */
    @GetMapping("/centre/me")
    public ResponseEntity<ApiResponse<List<BesoinUrgentResponse>>> getBesoinsUrgentsDuCentre() {
        Long centreId = getCentreIdFromCurrentUser();
        List<BesoinUrgentResponse> responses = besoinUrgentService.getBesoinsUrgentsByCentre(centreId);

        return ResponseEntity.ok(
                ApiResponse.<List<BesoinUrgentResponse>>builder()
                        .success(true)
                        .message("Besoins urgents récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les besoins urgents d'un centre par son ID
     * GET /api/besoins-urgents/centre/{centreId}
     */
    @GetMapping("/centre/{centreId}")
    public ResponseEntity<ApiResponse<List<BesoinUrgentResponse>>> getBesoinsUrgentsByCentre(
            @PathVariable Long centreId) {
        List<BesoinUrgentResponse> responses = besoinUrgentService.getBesoinsUrgentsByCentre(centreId);

        return ResponseEntity.ok(
                ApiResponse.<List<BesoinUrgentResponse>>builder()
                        .success(true)
                        .message("Besoins urgents récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les besoins urgents par groupe sanguin
     * GET /api/besoins-urgents/groupe/{groupe}
     */
    @GetMapping("/groupe/{groupe}")
    public ResponseEntity<ApiResponse<List<BesoinUrgentResponse>>> getBesoinsUrgentsByGroupe(
            @PathVariable GroupeSanguin groupe) {
        List<BesoinUrgentResponse> responses = besoinUrgentService.getBesoinsUrgentsByGroupe(groupe);

        return ResponseEntity.ok(
                ApiResponse.<List<BesoinUrgentResponse>>builder()
                        .success(true)
                        .message("Besoins urgents récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère un besoin urgent par son ID
     * GET /api/besoins-urgents/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BesoinUrgentResponse>> getBesoinUrgentById(
            @PathVariable Long id) {
        BesoinUrgentResponse response = besoinUrgentService.getBesoinUrgentById(id);

        return ResponseEntity.ok(
                ApiResponse.<BesoinUrgentResponse>builder()
                        .success(true)
                        .message("Besoin urgent récupéré avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Désactive un besoin urgent
     * PATCH /api/besoins-urgents/{id}/desactiver
     */
    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<ApiResponse<BesoinUrgentResponse>> desactiverBesoinUrgent(
            @PathVariable Long id) {
        BesoinUrgentResponse response = besoinUrgentService.desactiverBesoinUrgent(id);

        return ResponseEntity.ok(
                ApiResponse.<BesoinUrgentResponse>builder()
                        .success(true)
                        .message("Besoin urgent désactivé avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère l'ID du centre à partir de l'utilisateur connecté
     */
    // CORRECTION: l'ancienne version renvoyait toujours l'ID factice 1L,
    // donc tous les besoins urgents étaient rattachés au centre n°1.
    // On résout maintenant le vrai centre du compte connecté.
    private Long getCentreIdFromCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return centreCollecteService.getCentreEntityByEmail(email).getId();
    }
}
