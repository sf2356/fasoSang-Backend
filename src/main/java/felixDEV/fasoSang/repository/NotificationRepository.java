package felixDEV.fasoSang.repository;

import felixDEV.fasoSang.model.Notification;
import felixDEV.fasoSang.model.enums.TypeNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Notifications d'un donneur
    List<Notification> findByDonneurId(Long donneurId);

    // Notifications non lues d'un donneur
    List<Notification> findByDonneurIdAndLuFalse(Long donneurId);

    // Notifications par type
    List<Notification> findByType(TypeNotification type);

    // Compter les notifications non lues d'un donneur
    long countByDonneurIdAndLuFalse(Long donneurId);

    // Marquer comme lues
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.lu = true WHERE n.donneur.id = :donneurId")
    int marquerToutLu(@Param("donneurId") Long donneurId);
}
