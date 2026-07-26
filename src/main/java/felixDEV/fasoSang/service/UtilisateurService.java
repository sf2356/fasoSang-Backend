package felixDEV.fasoSang.service;

import felixDEV.fasoSang.dto.response.UtilisateurResponse;
import felixDEV.fasoSang.exception.ResourceNotFoundException;
import felixDEV.fasoSang.model.Utilisateur;
import felixDEV.fasoSang.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    public List<UtilisateurResponse> getAllUtilisateurs() {
        return utilisateurRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UtilisateurResponse updateActif(Long id, boolean actif) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID: " + id));
        utilisateur.setActif(actif);
        return toResponse(utilisateurRepository.save(utilisateur));
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        return UtilisateurResponse.builder()
                .id(u.getId()).email(u.getEmail()).nom(u.getNom()).prenom(u.getPrenom())
                .telephone(u.getTelephone()).role(u.getRole()).actif(u.isActif())
                .dateCreation(u.getDateCreation()).derniereConnexion(u.getDerniereConnexion())
                .build();
    }
}