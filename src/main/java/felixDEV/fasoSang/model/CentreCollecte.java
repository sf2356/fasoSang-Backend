package felixDEV.fasoSang.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "centre_collecte")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CentreCollecte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CORRECTION: @JoinColumn(name = "id") entrait en conflit avec la clé primaire
    // (colonne "id" mappée deux fois). On utilise une vraie colonne FK "utilisateur_id".
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", unique = true)
    private Utilisateur utilisateur;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String adresse;

    @Column(length = 20)
    private String telephone;

    @Column(name = "email_contact", length = 100)
    private String emailContact;

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(length = 50)
    private String region;

    @Column(length = 50)
    private String province;

    @Column(length = 50)
    private String ville;

    @Column(name = "capacite_stockage")
    private Integer capaciteStockage = 0;

    private boolean actif = true;
}
