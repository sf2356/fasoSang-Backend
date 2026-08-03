package felixDEV.fasoSang.dto.response;

import felixDEV.fasoSang.model.enums.TypeNotification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AJOUT: le contrôleur renvoyait directement l'entité JPA Notification,
 * ce qui exposait toute la grappe d'objets (donneur -> utilisateur -> mot de
 * passe hashé...) et plantait à la sérialisation des relations LAZY.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String sujet;
    private String message;
    private TypeNotification type;
    private LocalDateTime dateEnvoi;
    private boolean lu;
    private Long besoinUrgentId;
    private Long campagneId;
}
