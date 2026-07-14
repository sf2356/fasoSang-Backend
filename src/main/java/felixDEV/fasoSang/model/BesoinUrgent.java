package felixDEV.fasoSang.model;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.NiveauUrgence;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "besoin_urgent")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BesoinUrgent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "centre_id", nullable = false)
    @NotNull(message = "Le centre est obligatoire")
    private CentreCollecte centre;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", nullable = false)
    @NotNull(message = "Le groupe sanguin est obligatoire")
    private GroupeSanguin groupeSanguin;

    @Column(name = "quantite_necessaire", nullable = false)
    @Min(value = 1, message = "La quantité doit être au moins 1")
    @NotNull(message = "La quantité est obligatoire")
    private Integer quantiteNecessaire;

    @Enumerated(EnumType.STRING)
    private NiveauUrgence urgence = NiveauUrgence.NORMAL;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "date_expiration", nullable = false)
    @Future(message = "La date d'expiration doit être dans le futur")
    @NotNull(message = "La date d'expiration est obligatoire")
    private LocalDateTime dateExpiration;

    private boolean actif = true;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
}
