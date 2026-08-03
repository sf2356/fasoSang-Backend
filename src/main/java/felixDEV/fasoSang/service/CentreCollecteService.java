package felixDEV.fasoSang.service;

import felixDEV.fasoSang.dto.request.CentreRequest;
import felixDEV.fasoSang.dto.response.CentreResponse;
import felixDEV.fasoSang.exception.ResourceNotFoundException;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.repository.CentreCollecteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AJOUT: service du module "Gestion des centres" (exigé par le sujet),
 * absent du projet initial. Sert aussi à résoudre le centre du compte
 * connecté (remplace les "return 1L" factices des contrôleurs).
 */
@Service
@RequiredArgsConstructor
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
public class CentreCollecteService {

    private final CentreCollecteRepository centreCollecteRepository;

    /** Récupère tous les centres */
    public List<CentreResponse> getAllCentres() {
        return centreCollecteRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /** Récupère les centres actifs (visibles par les donneurs) */
    public List<CentreResponse> getCentresActifs() {
        return centreCollecteRepository.findByActifTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /** Récupère un centre par son ID */
    public CentreResponse getCentreById(Long id) {
        return mapToResponse(findEntity(id));
    }

    /** Récupère le centre lié au compte utilisateur connecté */
    public CentreResponse getCentreByUtilisateurEmail(String email) {
        return mapToResponse(getCentreEntityByEmail(email));
    }

    /** Récupère l'entité centre du compte connecté (usage interne contrôleurs) */
    public CentreCollecte getCentreEntityByEmail(String email) {
        return centreCollecteRepository.findByUtilisateurEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun centre associé au compte: " + email));
    }

    /** Met à jour un centre */
    @Transactional
    public CentreResponse updateCentre(Long id, CentreRequest request) {
        CentreCollecte centre = findEntity(id);
        centre.setNom(request.getNom());
        centre.setAdresse(request.getAdresse());
        if (request.getTelephone() != null) centre.setTelephone(request.getTelephone());
        if (request.getEmailContact() != null) centre.setEmailContact(request.getEmailContact());
        if (request.getLatitude() != null) centre.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) centre.setLongitude(request.getLongitude());
        if (request.getRegion() != null) centre.setRegion(request.getRegion());
        if (request.getProvince() != null) centre.setProvince(request.getProvince());
        if (request.getVille() != null) centre.setVille(request.getVille());
        if (request.getCapaciteStockage() != null) centre.setCapaciteStockage(request.getCapaciteStockage());
        return mapToResponse(centreCollecteRepository.save(centre));
    }

    /** Active/désactive un centre (ADMIN) */
    @Transactional
    public CentreResponse updateActif(Long id, boolean actif) {
        CentreCollecte centre = findEntity(id);
        centre.setActif(actif);
        return mapToResponse(centreCollecteRepository.save(centre));
    }

    private CentreCollecte findEntity(Long id) {
        return centreCollecteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Centre non trouvé avec l'ID: " + id));
    }

    private CentreResponse mapToResponse(CentreCollecte centre) {
        return CentreResponse.builder()
                .id(centre.getId())
                .nom(centre.getNom())
                .adresse(centre.getAdresse())
                .telephone(centre.getTelephone())
                .emailContact(centre.getEmailContact())
                .latitude(centre.getLatitude())
                .longitude(centre.getLongitude())
                .region(centre.getRegion())
                .province(centre.getProvince())
                .ville(centre.getVille())
                .capaciteStockage(centre.getCapaciteStockage())
                .actif(centre.isActif())
                .build();
    }
}
