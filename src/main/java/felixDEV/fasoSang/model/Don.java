package felixDEV.fasoSang.model;

import felixDEV.fasoSang.model.enums.StatutDon;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "don")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Don {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "donneur_id", nullable = false)
    @NotNull(message = "Le donneur est obligatoire")
    private Donneur donneur;

    @ManyToOne
    @JoinColumn(name = "campagne_id")
    private Campagne campagne;

    @ManyToOne
    @JoinColumn(name = "centre_id", nullable = false)
    @NotNull(message = "Le centre est obligatoire")
    private CentreCollecte centre;

    @Column(name = "date_don")
    private LocalDateTime dateDon;

    @Column(name = "volume_ml")
    private Integer volumeMl = 450;  // Volume standard en ml

    @Column(name = "pression_systolique")
    private Integer pressionSystolique;

    @Column(name = "pression_diastolique")
    private Integer pressionDiastolique;

    private Integer pouls;

    @Column(name = "temperature")
    private Double temperature;

    @Column(name = "taux_hemoglobine")
    private Double tauxHemoglobine;  // En g/dL

    @Column(columnDefinition = "TEXT")
    private String observations;

    @Column(name = "effets_secondaires")
    private String effetsSecondaires;

    @Enumerated(EnumType.STRING)
    private StatutDon statut = StatutDon.REALISE;

    @Column(name = "valide_par")
    private String validePar;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        if (dateDon == null) {
            dateDon = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (statut == StatutDon.REALISE && dateValidation == null) {
            dateValidation = LocalDateTime.now();
        }
    }
}
