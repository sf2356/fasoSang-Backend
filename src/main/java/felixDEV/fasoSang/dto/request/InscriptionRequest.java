package felixDEV.fasoSang.dto.request;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.processing.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InscriptionRequest {

    // ====== Champs Utilisateur ======
    @Email(message = "Email invalide")
    @NotBlank(message = "L'email est obligatoire")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String motDePasse;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^[0-9]{8,}$", message = "Le numéro de téléphone doit contenir au moins 8 chiffres")
    private String telephone;

    private Role role = Role.DONNEUR;

    // ====== Champs Donneur (si role = DONNEUR) ======
    private GroupeSanguin groupeSanguin;

    @DecimalMin(value = "50.0", message = "Le poids minimum est de 50 kg")
    private BigDecimal poids;

    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    // ====== Champs Centre (si role = CENTRE) ======
    private String nomCentre;
    private String adresseCentre;
    private String telephoneCentre;
    private String emailContact;

    // ====== Localisation ======
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String adresse;
    private String region;
    private String province;
    private String ville;
    private String commune;

}
