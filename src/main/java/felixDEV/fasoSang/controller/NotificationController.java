package felixDEV.fasoSang.controller;

import felixDEV.fasoSang.dto.response.ApiResponse;
import felixDEV.fasoSang.dto.response.NotificationResponse;
import felixDEV.fasoSang.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final felixDEV.fasoSang.service.DonneurService donneurService;

    /**
     * Récupère les notifications du donneur connecté
     * GET /api/notifications/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMesNotifications() {
        Long donneurId = getDonneurIdFromCurrentUser();
        List<NotificationResponse> notifications = notificationService.getNotificationsByDonneur(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<List<NotificationResponse>>builder()
                        .success(true)
                        .message("Notifications récupérées avec succès")
                        .data(notifications)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère les notifications non lues du donneur connecté
     * GET /api/notifications/me/non-lues
     */
    @GetMapping("/me/non-lues")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMesNotificationsNonLues() {
        Long donneurId = getDonneurIdFromCurrentUser();
        List<NotificationResponse> notifications = notificationService.getNotificationsNonLues(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<List<NotificationResponse>>builder()
                        .success(true)
                        .message("Notifications non lues récupérées avec succès")
                        .data(notifications)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Compte les notifications non lues du donneur connecté
     * GET /api/notifications/me/compte-non-lues
     */
    @GetMapping("/me/compte-non-lues")
    public ResponseEntity<ApiResponse<Long>> countNotificationsNonLues() {
        Long donneurId = getDonneurIdFromCurrentUser();
        long count = notificationService.countNotificationsNonLues(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<Long>builder()
                        .success(true)
                        .message("Nombre de notifications non lues récupéré avec succès")
                        .data(count)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Marque une notification comme lue
     * PATCH /api/notifications/{id}/lire
     */
    @PatchMapping("/{id}/lire")
    public ResponseEntity<ApiResponse<Void>> marquerNotificationLue(@PathVariable Long id) {
        notificationService.marquerNotificationLue(id);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Notification marquée comme lue")
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Marque toutes les notifications comme lues
     * PATCH /api/notifications/me/tout-lire
     */
    @PatchMapping("/me/tout-lire")
    public ResponseEntity<ApiResponse<Void>> marquerToutLu() {
        Long donneurId = getDonneurIdFromCurrentUser();
        notificationService.marquerToutLu(donneurId);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Toutes les notifications marquées comme lues")
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * Récupère l'ID du donneur à partir de l'utilisateur connecté
     */
    // CORRECTION: l'ancienne version renvoyait toujours l'ID factice 1L,
    // donc chaque donneur lisait les notifications du donneur n°1.
    private Long getDonneurIdFromCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return donneurService.getDonneurEntityByEmail(email).getId();
    }
}
