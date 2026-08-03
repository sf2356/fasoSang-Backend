package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.request.CentreRequest;
import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.CentreResponse;
import felixDEV.fasoSang.service.CentreCollecteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AJOUT: contrôleur du module "Gestion des centres" (exigé par le sujet),
 * absent du projet initial. Les donneurs peuvent consulter la liste des
 * centres actifs; chaque centre gère sa propre fiche.
 */
@RestController
@RequestMapping("/centres")
@RequiredArgsConstructor
public class CentreController {

    private final CentreCollecteService centreCollecteService;

    /**
     * Liste des centres actifs (visible par tout utilisateur connecté)
     * GET /api/centres
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CentreResponse>>> getCentres() {
        List<CentreResponse> responses = centreCollecteService.getCentresActifs();
        return ok("Centres récupérés avec succès", responses);
    }

    /**
     * Liste complète des centres (ADMIN)
     * GET /api/centres/tous
     */
    @GetMapping("/tous")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CentreResponse>>> getAllCentres() {
        return ok("Centres récupérés avec succès", centreCollecteService.getAllCentres());
    }

    /**
     * Fiche du centre connecté
     * GET /api/centres/me
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('CENTRE')")
    public ResponseEntity<ApiResponse<CentreResponse>> getMonCentre() {
        return ok("Centre récupéré avec succès",
                centreCollecteService.getCentreByUtilisateurEmail(getCurrentUserEmail()));
    }

    /**
     * Mise à jour de la fiche du centre connecté
     * PUT /api/centres/me
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('CENTRE')")
    public ResponseEntity<ApiResponse<CentreResponse>> updateMonCentre(
            @Valid @RequestBody CentreRequest request) {
        CentreResponse me = centreCollecteService.getCentreByUtilisateurEmail(getCurrentUserEmail());
        return ok("Centre mis à jour avec succès",
                centreCollecteService.updateCentre(me.getId(), request));
    }

    /**
     * Détail d'un centre
     * GET /api/centres/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CentreResponse>> getCentreById(@PathVariable Long id) {
        return ok("Centre récupéré avec succès", centreCollecteService.getCentreById(id));
    }

    /**
     * Activation/désactivation d'un centre (ADMIN)
     * PATCH /api/centres/{id}/actif?actif=true|false
     */
    @PatchMapping("/{id}/actif")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CentreResponse>> updateActif(
            @PathVariable Long id, @RequestParam boolean actif) {
        return ok("Statut du centre mis à jour", centreCollecteService.updateActif(id, actif));
    }

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }
}
