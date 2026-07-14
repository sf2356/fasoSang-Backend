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
    private Integer volumeMl = 450;

    @Column(name = "pression_systolique")
    private Integer pressionSystolique;

    @Column(name = "pression_diastolique")
    private Integer pressionDiastolique;

    private Integer pouls;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @Enumerated(EnumType.STRING)
    private StatutDon statut = StatutDon.REALISE;

    @PrePersist
    protected void onCreate() {
        dateDon = LocalDateTime.now();
    }
}
