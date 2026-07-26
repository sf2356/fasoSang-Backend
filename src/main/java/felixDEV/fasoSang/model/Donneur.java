package felixDEV.fasoSang.model;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "donneur")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Donneur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CORRECTION: @JoinColumn(name = "id") entrait en conflit avec la clé primaire
    // (colonne "id" mappée deux fois). On utilise une vraie colonne FK "utilisateur_id".
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", nullable = false)
    @NotNull(message = "Le groupe sanguin est obligatoire")
    private GroupeSanguin groupeSanguin;

    @Column(nullable = false)
    @DecimalMin(value = "50.0", message = "Le poids minimum est de 50 kg")
    @NotNull(message = "Le poids est obligatoire")
    private BigDecimal poids;

    @Column(name = "date_naissance", nullable = false)
    @Past(message = "La date de naissance doit être dans le passé")
    @NotNull(message = "La date de naissance est obligatoire")
    private LocalDate dateNaissance;

    @Column(name = "age")
    private Integer age;

    private boolean disponible = true;

    @Column(name = "dernier_don")
    private LocalDate dernierDon;

    @Column(name = "prochain_don")
    private LocalDate prochainDon;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(columnDefinition = "TEXT")
    private String adresse;

    @Column(length = 50)
    private String region;

    @Column(length = 50)
    private String province;

    @Column(length = 50)
    private String ville;

    @Column(length = 50)
    private String commune;

    @PrePersist
    @PreUpdate
    protected void calculateAgeAndNextDon() {
        // CORRECTION: le calcul (année - année) surestimait l'âge tant que
        // l'anniversaire n'était pas passé. java.time.Period donne l'âge exact.
        if (dateNaissance != null) {
            this.age = java.time.Period.between(dateNaissance, LocalDate.now()).getYears();
            if (this.age < 18) {
                throw new IllegalStateException("Le donneur doit avoir au moins 18 ans");
            }
        }

        // Calcul de la date du prochain don
        if (dernierDon != null) {
            this.prochainDon = dernierDon.plusMonths(3);
        }
    }
}
