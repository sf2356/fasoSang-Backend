package felixDEV.fasoSang.service;

import felixDEV.fasoSang.dto.request.DonneurRequest;
import felixDEV.fasoSang.dto.response.DonneurResponse;
import felixDEV.fasoSang.exception.ResourceNotFoundException;
import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.Utilisateur;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.repository.DonneurRepository;
import felixDEV.fasoSang.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonneurService {

    private final DonneurRepository donneurRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Récupère un donneur par son ID
     */
    public DonneurResponse getDonneurById(Long id) {
        Donneur donneur = donneurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé avec l'ID: " + id));
        return mapToResponse(donneur);
    }

    /**
     * Récupère un donneur par son email
     */
    public DonneurResponse getDonneurByEmail(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        Donneur donneur = donneurRepository.findById(utilisateur.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé"));
        return mapToResponse(donneur);
    }

    /**
     * Récupère tous les donneurs
     */
    public List<DonneurResponse> getAllDonneurs() {
        return donneurRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les donneurs par groupe sanguin
     */
    public List<DonneurResponse> getDonneursByGroupe(GroupeSanguin groupeSanguin) {
        return donneurRepository.findByGroupeSanguin(groupeSanguin).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les donneurs disponibles
     */
    public List<DonneurResponse> getDonneursDisponibles() {
        return donneurRepository.findByDisponibleTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les donneurs compatibles pour un groupe sanguin
     */
    public List<DonneurResponse> getDonneursCompatibles(GroupeSanguin groupeSanguin) {
        LocalDate dateLimite = LocalDate.now().minusMonths(3);
        return donneurRepository.findDonneursCompatibles(groupeSanguin, dateLimite).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour un donneur
     */
    @Transactional
    public DonneurResponse updateDonneur(Long id, DonneurRequest request) {
        Donneur donneur = donneurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé avec l'ID: " + id));

        // Mettre à jour l'utilisateur
        Utilisateur utilisateur = donneur.getUtilisateur();
        utilisateur.setNom(request.getNom());
        utilisateur.setPrenom(request.getPrenom());
        utilisateur.setTelephone(request.getTelephone());
        utilisateurRepository.save(utilisateur);

        // Mettre à jour le donneur
        donneur.setGroupeSanguin(request.getGroupeSanguin());
        donneur.setPoids(request.getPoids());
        donneur.setDateNaissance(request.getDateNaissance());
        donneur.setLatitude(request.getLatitude());
        donneur.setLongitude(request.getLongitude());
        donneur.setAdresse(request.getAdresse());
        donneur.setRegion(request.getRegion());
        donneur.setProvince(request.getProvince());
        donneur.setVille(request.getVille());
        donneur.setCommune(request.getCommune());

        donneur = donneurRepository.save(donneur);
        return mapToResponse(donneur);
    }

    /**
     * Met à jour la disponibilité d'un donneur
     */
    @Transactional
    public void updateDisponibilite(Long id, boolean disponible) {
        Donneur donneur = donneurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé avec l'ID: " + id));
        donneur.setDisponible(disponible);
        donneurRepository.save(donneur);
    }

    /**
     * Compte le nombre total de donneurs
     */
    public long countDonneurs() {
        return donneurRepository.count();
    }

    /**
     * Compte le nombre de donneurs disponibles
     */
    public long countDonneursDisponibles() {
        return donneurRepository.countByDisponibleTrue();
    }

    /**
     * Statistiques par groupe sanguin
     */
    public List<Object[]> countByGroupeSanguin() {
        return donneurRepository.countByGroupeSanguin();
    }

    /**
     * Convertit un Donneur en DonneurResponse
     */
    private DonneurResponse mapToResponse(Donneur donneur) {
        return DonneurResponse.builder()
                .id(donneur.getId())
                .email(donneur.getUtilisateur().getEmail())
                .nom(donneur.getUtilisateur().getNom())
                .prenom(donneur.getUtilisateur().getPrenom())
                .telephone(donneur.getUtilisateur().getTelephone())
                .groupeSanguin(donneur.getGroupeSanguin())
                .poids(donneur.getPoids())
                .age(donneur.getAge())
                .dateNaissance(donneur.getDateNaissance())
                .disponible(donneur.isDisponible())
                .dernierDon(donneur.getDernierDon())
                .prochainDon(donneur.getProchainDon())
                .latitude(donneur.getLatitude())
                .longitude(donneur.getLongitude())
                .adresse(donneur.getAdresse())
                .region(donneur.getRegion())
                .province(donneur.getProvince())
                .ville(donneur.getVille())
                .commune(donneur.getCommune())
                .build();
    }
}
