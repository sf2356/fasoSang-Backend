package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.request.DonRequest;
import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.DonResponse;
import felixDEV.fasoSang.dto.response.DonStatistiqueResponse;
import felixDEV.fasoSang.model.enums.StatutDon;
import felixDEV.fasoSang.service.DonService;
import felixDEV.fasoSang.service.DonneurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/*
* Controller pour la gestion des operations sur les dons de sang .
* */

@RestController
@RequestMapping("/dons")
@RequiredArgsConstructor
public class DonController {

    private final DonService donService;
    private final DonneurService donneurService;

    // ====== Opérations CRUD ======

    /**
     * Enregistre un nouveau don
     * POST /api/dons
     * Accessible par CENTRE et ADMIN
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<DonResponse>> createDon(
            @Valid @RequestBody DonRequest request) {

        DonResponse response = donService.createDon(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<DonResponse>builder()
                        .success(true)
                        .message("Don enregistré avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère tous les dons
     * GET /api/dons
     * Accessible par CENTRE et ADMIN
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<DonResponse>>> getAllDons() {
        List<DonResponse> responses = donService.getAllDons();

        return ResponseEntity.ok(
                ApiResponse.<List<DonResponse>>builder()
                        .success(true)
                        .message("Dons récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère un don par son ID
     * GET /api/dons/{id}
     * Accessible par DONNEUR (son propre don), CENTRE, ADMIN
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DonResponse>> getDonById(@PathVariable Long id) {
        DonResponse response = donService.getDonById(id);

        return ResponseEntity.ok(
                ApiResponse.<DonResponse>builder()
                        .success(true)
                        .message("Don récupéré avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère tous les dons d'un donneur
     * GET /api/dons/donneur/{donneurId}
     * Accessible par DONNEUR (son propre historique), CENTRE, ADMIN
     */
    @GetMapping("/donneur/{donneurId}")
    public ResponseEntity<ApiResponse<List<DonResponse>>> getDonsByDonneur(
            @PathVariable Long donneurId) {

        List<DonResponse> responses = donService.getDonsByDonneur(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<List<DonResponse>>builder()
                        .success(true)
                        .message("Dons du donneur récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les dons du donneur connecté (son historique)
     * GET /api/dons/me
     * Accessible par DONNEUR uniquement
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('DONNEUR')")
    public ResponseEntity<ApiResponse<List<DonResponse>>> getMesDons() {
        Long donneurId = getDonneurIdFromCurrentUser();
        List<DonResponse> responses = donService.getDonsByDonneur(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<List<DonResponse>>builder()
                        .success(true)
                        .message("Mon historique de dons récupéré avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les dons d'un centre
     * GET /api/dons/centre/{centreId}
     * Accessible par CENTRE (son propre centre), ADMIN
     */
    @GetMapping("/centre/{centreId}")
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<DonResponse>>> getDonsByCentre(
            @PathVariable Long centreId) {

        List<DonResponse> responses = donService.getDonsByCentre(centreId);

        return ResponseEntity.ok(
                ApiResponse.<List<DonResponse>>builder()
                        .success(true)
                        .message("Dons du centre récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les dons d'une campagne
     * GET /api/dons/campagne/{campagneId}
     * Accessible par CENTRE, ADMIN
     */
    @GetMapping("/campagne/{campagneId}")
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<DonResponse>>> getDonsByCampagne(
            @PathVariable Long campagneId) {

        List<DonResponse> responses = donService.getDonsByCampagne(campagneId);

        return ResponseEntity.ok(
                ApiResponse.<List<DonResponse>>builder()
                        .success(true)
                        .message("Dons de la campagne récupérés avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Met à jour un don
     * PUT /api/dons/{id}
     * Accessible par CENTRE, ADMIN
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<DonResponse>> updateDon(
            @PathVariable Long id,
            @Valid @RequestBody DonRequest request) {

        DonResponse response = donService.updateDon(id, request);

        return ResponseEntity.ok(
                ApiResponse.<DonResponse>builder()
                        .success(true)
                        .message("Don mis à jour avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Met à jour le statut d'un don
     * PATCH /api/dons/{id}/statut
     * Accessible par CENTRE, ADMIN
     */
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<DonResponse>> updateStatut(
            @PathVariable Long id,
            @RequestParam StatutDon statut,
            @RequestParam(required = false) String validePar) {

        String validateur = validePar != null ? validePar : getCurrentUserEmail();
        DonResponse response = donService.updateStatut(id, statut, validateur);

        return ResponseEntity.ok(
                ApiResponse.<DonResponse>builder()
                        .success(true)
                        .message("Statut du don mis à jour avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Supprime un don
     * DELETE /api/dons/{id}
     * Accessible par ADMIN uniquement
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDon(@PathVariable Long id) {
        donService.deleteDon(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Don supprimé avec succès")
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    // ====== Statistiques ======

    /**
     * Récupère les statistiques de dons
     * GET /api/dons/statistiques
     * Accessible par CENTRE, ADMIN
     */
    @GetMapping("/statistiques")
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<DonStatistiqueResponse>> getDonStatistiques() {
        DonStatistiqueResponse stats = donService.getDonStatistiques(null);

        return ResponseEntity.ok(
                ApiResponse.<DonStatistiqueResponse>builder()
                        .success(true)
                        .message("Statistiques de dons récupérées avec succès")
                        .data(stats)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les statistiques de dons pour un donneur spécifique
     * GET /api/dons/statistiques/donneur/{donneurId}
     * Accessible par DONNEUR (son propre), CENTRE, ADMIN
     */
    @GetMapping("/statistiques/donneur/{donneurId}")
    public ResponseEntity<ApiResponse<DonStatistiqueResponse>> getDonStatistiquesByDonneur(
            @PathVariable Long donneurId) {

        DonStatistiqueResponse stats = donService.getDonStatistiques(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<DonStatistiqueResponse>builder()
                        .success(true)
                        .message("Statistiques du donneur récupérées avec succès")
                        .data(stats)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les statistiques de dons pour le donneur connecté
     * GET /api/dons/statistiques/me
     * Accessible par DONNEUR uniquement
     */
    @GetMapping("/statistiques/me")
    @PreAuthorize("hasRole('DONNEUR')")
    public ResponseEntity<ApiResponse<DonStatistiqueResponse>> getMesStatistiquesDons() {
        Long donneurId = getDonneurIdFromCurrentUser();
        DonStatistiqueResponse stats = donService.getDonStatistiques(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<DonStatistiqueResponse>builder()
                        .success(true)
                        .message("Mes statistiques de dons récupérées avec succès")
                        .data(stats)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Vérifie si le donneur connecté peut donner
     * GET /api/dons/me/peut-donner
     * Accessible par DONNEUR uniquement
     */
    @GetMapping("/me/peut-donner")
    @PreAuthorize("hasRole('DONNEUR')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> peutDonner() {
        Long donneurId = getDonneurIdFromCurrentUser();

        boolean peutDonner = donService.peutDonner(donneurId);
        Map<String, String> motifs = donService.getMotifsIndisponibilite(donneurId);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("peutDonner", peutDonner);
        result.put("motifs", motifs);

        return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message(peutDonner ? "Vous pouvez donner" : "Vous ne pouvez pas donner actuellement")
                        .data(result)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Vérifie si un donneur peut donner (pour les centres)
     * GET /api/dons/peut-donner/{donneurId}
     * Accessible par CENTRE, ADMIN
     */
    @GetMapping("/peut-donner/{donneurId}")
    @PreAuthorize("hasAnyRole('CENTRE', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> peutDonnerDonneur(
            @PathVariable Long donneurId) {

        boolean peutDonner = donService.peutDonner(donneurId);
        Map<String, String> motifs = donService.getMotifsIndisponibilite(donneurId);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("donneurId", donneurId);
        result.put("peutDonner", peutDonner);
        result.put("motifs", motifs);

        return ResponseEntity.ok(
                ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message(peutDonner ? "Le donneur peut donner" : "Le donneur ne peut pas donner actuellement")
                        .data(result)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    // ====== Méthodes utilitaires ======

    /**
     * Récupère l'email de l'utilisateur connecté
     */
    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    /**
     * Récupère l'ID du donneur à partir de l'utilisateur connecté
     */
    // CORRECTION: l'ancienne version renvoyait toujours l'ID factice 1L,
    // donc chaque donneur voyait l'historique du donneur n°1.
    private Long getDonneurIdFromCurrentUser() {
        String email = getCurrentUserEmail();
        return donneurService.getDonneurEntityByEmail(email).getId();
    }
}
