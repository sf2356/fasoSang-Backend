package felixDEV.fasoSang.dto.request;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonneurRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^[0-9]{8,}$", message = "Le numéro de téléphone doit contenir au moins 8 chiffres")
    private String telephone;

    private GroupeSanguin groupeSanguin;

    @DecimalMin(value = "50.0", message = "Le poids minimum est de 50 kg")
    private BigDecimal poids;

    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    private BigDecimal latitude;
    private BigDecimal longitude;
    private String adresse;
    private String region;
    private String province;
    private String ville;
    private String commune;
}
