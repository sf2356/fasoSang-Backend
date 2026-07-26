package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.UtilisateurResponse;
import felixDEV.fasoSang.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UtilisateurResponse>>> getAll() {
        return ok("Utilisateurs récupérés avec succès", utilisateurService.getAllUtilisateurs());
    }

    @PatchMapping("/{id}/actif")
    public ResponseEntity<ApiResponse<UtilisateurResponse>> updateActif(
            @PathVariable Long id, @RequestParam boolean actif) {
        return ok("Statut mis à jour", utilisateurService.updateActif(id, actif));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true).message(message).data(data)
                .timestamp(LocalDateTime.now().toString()).build());
    }
}