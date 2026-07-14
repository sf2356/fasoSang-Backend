package felixDEV.fasoSang.model;

import felixDEV.fasoSang.model.enums.TypeNotification;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "donneur_id", nullable = false)
    @NotNull(message = "Le donneur est obligatoire")
    private Donneur donneur;

    @ManyToOne
    @JoinColumn(name = "besoin_urgent_id")
    private BesoinUrgent besoinUrgent;

    @ManyToOne
    @JoinColumn(name = "campagne_id")
    private Campagne campagne;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Le sujet est obligatoire")
    private String sujet;

    @Column(nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Le message est obligatoire")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Le type est obligatoire")
    private TypeNotification type;

    @Column(name = "date_envoi")
    private LocalDateTime dateEnvoi;

    private boolean lu = false;

    @PrePersist
    protected void onCreate() {
        dateEnvoi = LocalDateTime.now();
    }
}
