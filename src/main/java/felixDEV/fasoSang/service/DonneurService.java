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
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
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
     * CORRECTION: l'ID du profil donneur n'est pas l'ID de l'utilisateur
     * (donneurRepository.findById(utilisateur.getId()) renvoyait le mauvais
     * profil ou rien). On passe par la relation utilisateur.
     */
    public DonneurResponse getDonneurByEmail(String email) {
        Donneur donneur = donneurRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Profil donneur non trouvé pour l'email: " + email));
        return mapToResponse(donneur);
    }

    /**
     * Récupère l'entité Donneur du compte connecté (usage interne contrôleurs)
     */
    public Donneur getDonneurEntityByEmail(String email) {
        return donneurRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Profil donneur non trouvé pour l'email: " + email));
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
        // CORRECTION: ne pas écraser des champs obligatoires avec null
        // quand le client n'envoie qu'une mise à jour partielle.
        if (request.getGroupeSanguin() != null) donneur.setGroupeSanguin(request.getGroupeSanguin());
        if (request.getPoids() != null) donneur.setPoids(request.getPoids());
        if (request.getDateNaissance() != null) donneur.setDateNaissance(request.getDateNaissance());
        if (request.getLatitude() != null) donneur.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) donneur.setLongitude(request.getLongitude());
        if (request.getAdresse() != null) donneur.setAdresse(request.getAdresse());
        if (request.getRegion() != null) donneur.setRegion(request.getRegion());
        if (request.getProvince() != null) donneur.setProvince(request.getProvince());
        if (request.getVille() != null) donneur.setVille(request.getVille());
        if (request.getCommune() != null) donneur.setCommune(request.getCommune());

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
     * AJOUT (exigence du sujet): classification / recherche des donneurs
     * par localité (région, province, ville, commune)
     */
    public List<DonneurResponse> getDonneursByLocalite(String region, String province, String ville, String commune) {
        return donneurRepository.findByLocalite(
                        emptyToNull(region), emptyToNull(province), emptyToNull(ville), emptyToNull(commune)).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * AJOUT: répartition des donneurs par région (statistiques localité)
     */
    public java.util.Map<String, Long> repartitionParRegion() {
        java.util.Map<String, Long> map = new java.util.LinkedHashMap<>();
        for (Object[] row : donneurRepository.countByRegion()) {
            map.put(row[0] != null ? row[0].toString() : "Non renseignée", (Long) row[1]);
        }
        return map;
    }

    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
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
