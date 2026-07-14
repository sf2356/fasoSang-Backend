package felixDEV.fasoSang.dto.request;

import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.NiveauUrgence;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BesoinUrgentRequest {

    @NotNull(message = "Le groupe sanguin est obligatoire")
    private GroupeSanguin groupeSanguin;

    @Min(value = 1, message = "La quantité doit être au moins 1")
    @NotNull(message = "La quantité est obligatoire")
    private Integer quantiteNecessaire;

    private NiveauUrgence urgence = NiveauUrgence.NORMAL;

    private String description;

    @NotNull(message = "La date d'expiration est obligatoire")
    @Future(message = "La date d'expiration doit être dans le futur")
    private LocalDateTime dateExpiration;
}
