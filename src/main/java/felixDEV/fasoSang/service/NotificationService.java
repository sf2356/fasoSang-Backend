package felixDEV.fasoSang.service;

import felixDEV.fasoSang.model.BesoinUrgent;
import felixDEV.fasoSang.model.Campagne;
import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.Notification;
import felixDEV.fasoSang.model.enums.TypeNotification;
import felixDEV.fasoSang.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    /**
     * Notifie les donneurs compatibles pour un besoin urgent
     */
    @Transactional
    public void notifierDonneursCompatibles(List<Donneur> donneurs, BesoinUrgent besoinUrgent) {
        String sujet = String.format("🚨 URGENT: Besoin de sang %s",
                besoinUrgent.getGroupeSanguin().getCode());

        for (Donneur donneur : donneurs) {
            // CORRECTION: le message était construit une seule fois avec le nom du
            // PREMIER donneur (donneurs.get(0)) et envoyé tel quel à tous les autres.
            // Il faut le personnaliser pour chaque destinataire.
            String message = String.format(
                    "Bonjour %s %s,\n\n" +
                            "Un besoin urgent de sang de groupe %s a été signalé par le centre %s.\n\n" +
                            "📋 Détails:\n" +
                            "• Groupe sanguin: %s\n" +
                            "• Quantité nécessaire: %d unité(s)\n" +
                            "• Niveau d'urgence: %s\n" +
                            "• Date d'expiration: %s\n\n" +
                            "Si vous êtes disponible, veuillez vous rendre au centre le plus proche.\n\n" +
                            "Merci pour votre générosité !\n" +
                            "L'équipe FasoSang",
                    donneur.getUtilisateur().getPrenom(),
                    donneur.getUtilisateur().getNom(),
                    besoinUrgent.getGroupeSanguin().getCode(),
                    besoinUrgent.getCentre().getNom(),
                    besoinUrgent.getGroupeSanguin().getCode(),
                    besoinUrgent.getQuantiteNecessaire(),
                    besoinUrgent.getUrgence().getLabel(),
                    besoinUrgent.getDateExpiration().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            );
            // Créer la notification en base de données
            Notification notification = Notification.builder()
                    .donneur(donneur)
                    .besoinUrgent(besoinUrgent)
                    .sujet(sujet)
                    .message(message)
                    .type(TypeNotification.URGENT)
                    .dateEnvoi(LocalDateTime.now())
                    .lu(false)
                    .build();

            notificationRepository.save(notification);

            // Envoyer l'email
            try {
                emailService.sendEmail(
                        donneur.getUtilisateur().getEmail(),
                        sujet,
                        message
                );
            } catch (Exception e) {
                System.err.println("❌ Erreur email pour " +
                        donneur.getUtilisateur().getEmail() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Notifie les donneurs pour un rappel de campagne
     */
    @Transactional
    public void notifierRappelCampagne(List<Donneur> donneurs, Campagne campagne) {
        String sujet = String.format("📅 Rappel: Campagne de don \"%s\"", campagne.getTitre());

        for (Donneur donneur : donneurs) {
            // CORRECTION: même bug que pour les besoins urgents — le message doit
            // être personnalisé pour chaque donneur, pas figé sur donneurs.get(0).
            String message = String.format(
                    "Bonjour %s %s,\n\n" +
                            "Nous vous rappelons la campagne de don de sang \"%s\".\n\n" +
                            "📋 Détails:\n" +
                            "• Lieu: %s\n" +
                            "• Date: %s\n" +
                            "• Heure: %s\n\n" +
                            "Votre participation est précieuse pour sauver des vies.\n\n" +
                            "L'équipe FasoSang",
                    donneur.getUtilisateur().getPrenom(),
                    donneur.getUtilisateur().getNom(),
                    campagne.getTitre(),
                    campagne.getLieu(),
                    campagne.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    campagne.getDateDebut().format(DateTimeFormatter.ofPattern("HH:mm"))
            );
            Notification notification = Notification.builder()
                    .donneur(donneur)
                    .campagne(campagne)
                    .sujet(sujet)
                    .message(message)
                    .type(TypeNotification.RAPPEL)
                    .dateEnvoi(LocalDateTime.now())
                    .lu(false)
                    .build();

            notificationRepository.save(notification);

            try {
                emailService.sendEmail(
                        donneur.getUtilisateur().getEmail(),
                        sujet,
                        message
                );
            } catch (Exception e) {
                System.err.println("❌ Erreur email pour " +
                        donneur.getUtilisateur().getEmail() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Récupère les notifications d'un donneur
     * CORRECTION: on renvoie des DTO (NotificationResponse) au lieu des entités JPA
     */
    public List<felixDEV.fasoSang.dto.response.NotificationResponse> getNotificationsByDonneur(Long donneurId) {
        return notificationRepository.findByDonneurId(donneurId).stream()
                .map(this::mapToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Récupère les notifications non lues d'un donneur
     */
    public List<felixDEV.fasoSang.dto.response.NotificationResponse> getNotificationsNonLues(Long donneurId) {
        return notificationRepository.findByDonneurIdAndLuFalse(donneurId).stream()
                .map(this::mapToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    private felixDEV.fasoSang.dto.response.NotificationResponse mapToResponse(Notification n) {
        return felixDEV.fasoSang.dto.response.NotificationResponse.builder()
                .id(n.getId())
                .sujet(n.getSujet())
                .message(n.getMessage())
                .type(n.getType())
                .dateEnvoi(n.getDateEnvoi())
                .lu(n.isLu())
                .besoinUrgentId(n.getBesoinUrgent() != null ? n.getBesoinUrgent().getId() : null)
                .campagneId(n.getCampagne() != null ? n.getCampagne().getId() : null)
                .build();
    }

    /**
     * Compte les notifications non lues d'un donneur
     */
    public long countNotificationsNonLues(Long donneurId) {
        return notificationRepository.countByDonneurIdAndLuFalse(donneurId);
    }

    /**
     * Marque une notification comme lue
     */
    @Transactional
    public void marquerNotificationLue(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        notification.setLu(true);
        notificationRepository.save(notification);
    }

    /**
     * Marque toutes les notifications d'un donneur comme lues
     */
    @Transactional
    public void marquerToutLu(Long donneurId) {
        notificationRepository.marquerToutLu(donneurId);
    }
}
