package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.request.DonneurRequest;
import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.DonneurResponse;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.service.DonneurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/donneurs")
@RequiredArgsConstructor
public class DonneurController {

    private final DonneurService donneurService;

    /**
     * Récupère le profil du donneur connecté
     * GET /api/donneurs/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<DonneurResponse>> getCurrentDonneur() {
        String email = getCurrentUserEmail();
        DonneurResponse response = donneurService.getDonneurByEmail(email);

        return ResponseEntity.ok(
                ApiResponse.<DonneurResponse>builder()
                        .success(true)
                        .message("Profil récupéré avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Met à jour le profil du donneur connecté
     * PUT /api/donneurs/me
     */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<DonneurResponse>> updateCurrentDonneur(
            @Valid @RequestBody DonneurRequest request) {

        String email = getCurrentUserEmail();
        DonneurResponse current = donneurService.getDonneurByEmail(email);
        DonneurResponse response = donneurService.updateDonneur(current.getId(), request);

        return ResponseEntity.ok(
                ApiResponse.<DonneurResponse>builder()
                        .success(true)
                        .message("Profil mis à jour avec succès")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Met à jour la disponibilité du donneur
     * PATCH /api/donneurs/me/disponibilite
     */
    @PatchMapping("/me/disponibilite")
    public ResponseEntity<ApiResponse<Void>> updateDisponibilite(
            @RequestParam boolean disponible) {

        String email = getCurrentUserEmail();
        DonneurResponse current = donneurService.getDonneurByEmail(email);
        donneurService.updateDisponibilite(current.getId(), disponible);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Disponibilité mise à jour avec succès")
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère tous les donneurs (Admin/Centre)
     * GET /api/donneurs
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DonneurResponse>>> getAllDonneurs() {
        List<DonneurResponse> responses = donneurService.getAllDonneurs();

        return ResponseEntity.ok(
                ApiResponse.<List<DonneurResponse>>builder()
                        .success(true)
                        .message("Liste des donneurs récupérée avec succès")
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Recherche des donneurs par groupe sanguin
     * GET /api/donneurs/recherche/groupe?groupe=A_PLUS
     */
    @GetMapping("/recherche/groupe")
    public ResponseEntity<ApiResponse<List<DonneurResponse>>> rechercherParGroupe(
            @RequestParam GroupeSanguin groupe) {
        List<DonneurResponse> responses = donneurService.getDonneursByGroupe(groupe);

        return ResponseEntity.ok(
                ApiResponse.<List<DonneurResponse>>builder()
                        .success(true)
                        .message("Donneurs trouvés: " + responses.size())
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * AJOUT (exigence du sujet): classification / recherche des donneurs par
     * localité (région, province, ville, commune). Tous les filtres sont optionnels.
     * GET /api/donneurs/recherche/localite?region=Centre&ville=Ouagadougou
     */
    @GetMapping("/recherche/localite")
    public ResponseEntity<ApiResponse<List<DonneurResponse>>> rechercherParLocalite(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String commune) {

        List<DonneurResponse> responses = donneurService.getDonneursByLocalite(region, province, ville, commune);

        return ResponseEntity.ok(
                ApiResponse.<List<DonneurResponse>>builder()
                        .success(true)
                        .message("Donneurs trouvés: " + responses.size())
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * AJOUT: répartition des donneurs par région
     * GET /api/donneurs/repartition/region
     */
    @GetMapping("/repartition/region")
    public ResponseEntity<ApiResponse<java.util.Map<String, Long>>> repartitionParRegion() {
        return ResponseEntity.ok(
                ApiResponse.<java.util.Map<String, Long>>builder()
                        .success(true)
                        .message("Répartition des donneurs par région")
                        .data(donneurService.repartitionParRegion())
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les donneurs disponibles
     * GET /api/donneurs/disponibles
     */
    @GetMapping("/disponibles")
    public ResponseEntity<ApiResponse<List<DonneurResponse>>> getDonneursDisponibles() {
        List<DonneurResponse> responses = donneurService.getDonneursDisponibles();

        return ResponseEntity.ok(
                ApiResponse.<List<DonneurResponse>>builder()
                        .success(true)
                        .message("Donneurs disponibles: " + responses.size())
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les donneurs compatibles pour un groupe sanguin
     * GET /api/donneurs/compatibles?groupe=A_PLUS
     */
    @GetMapping("/compatibles")
    public ResponseEntity<ApiResponse<List<DonneurResponse>>> getDonneursCompatibles(
            @RequestParam GroupeSanguin groupe) {
        List<DonneurResponse> responses = donneurService.getDonneursCompatibles(groupe);

        return ResponseEntity.ok(
                ApiResponse.<List<DonneurResponse>>builder()
                        .success(true)
                        .message("Donneurs compatibles trouvés: " + responses.size())
                        .data(responses)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère un donneur par son ID (Admin/Centre)
     * GET /api/donneurs/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DonneurResponse>> getDonneurById(
            @PathVariable Long id) {
        DonneurResponse response = donneurService.getDonneurById(id);

        return ResponseEntity.ok(
                ApiResponse.<DonneurResponse>builder()
                        .success(true)
                        .message("Donneur trouvé")
                        .data(response)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère l'email de l'utilisateur connecté
     */
    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
