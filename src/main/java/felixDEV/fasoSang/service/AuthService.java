package felixDEV.fasoSang.service;

import felixDEV.fasoSang.config.JwtService;
import felixDEV.fasoSang.dto.request.InscriptionRequest;
import felixDEV.fasoSang.dto.request.LoginRequest;
import felixDEV.fasoSang.dto.response.AuthResponse;
import felixDEV.fasoSang.exception.UnauthorizedException;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.Utilisateur;
import felixDEV.fasoSang.model.enums.Role;
import felixDEV.fasoSang.repository.CentreCollecteRepository;
import felixDEV.fasoSang.repository.DonneurRepository;
import felixDEV.fasoSang.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final DonneurRepository donneurRepository;
    private final CentreCollecteRepository centreCollecteRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Inscription d'un nouvel utilisateur (donneur ou centre)
     */
    @Transactional
    public AuthResponse register(InscriptionRequest request) {
        // 1. Vérifier si l'utilisateur existe déjà
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new UnauthorizedException("Un utilisateur avec cet email existe déjà");
        }

        // 2. Créer l'utilisateur
        Utilisateur utilisateur = Utilisateur.builder()
                .email(request.getEmail())
                .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .telephone(request.getTelephone())
                .role(request.getRole() != null ? request.getRole() : Role.DONNEUR)
                .actif(true)
                .dateCreation(LocalDateTime.now())
                .build();

        utilisateur = utilisateurRepository.save(utilisateur);

        // 3. Créer le profil spécifique selon le rôle
        if (utilisateur.getRole() == Role.DONNEUR) {
            createDonneurProfile(utilisateur, request);
        } else if (utilisateur.getRole() == Role.CENTRE) {
            createCentreProfile(utilisateur, request);
        }

        // 4. Générer le token JWT
        String token = jwtService.generateToken(utilisateur);

        // 5. Retourner la réponse
        return AuthResponse.builder()
                .token(token)
                .email(utilisateur.getEmail())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .role(utilisateur.getRole())
                .message("Inscription réussie")
                .success(true)
                .build();
    }

    /**
     * Crée le profil donneur
     */
    private void createDonneurProfile(Utilisateur utilisateur, InscriptionRequest request) {
        Donneur donneur = Donneur.builder()
                .utilisateur(utilisateur)
                .groupeSanguin(request.getGroupeSanguin())
                .poids(request.getPoids())
                .dateNaissance(request.getDateNaissance())
                .disponible(true)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .adresse(request.getAdresse())
                .region(request.getRegion())
                .province(request.getProvince())
                .ville(request.getVille())
                .commune(request.getCommune())
                .build();
        donneurRepository.save(donneur);
    }

    /**
     * Crée le profil centre
     */
    private void createCentreProfile(Utilisateur utilisateur, InscriptionRequest request) {
        CentreCollecte centre = CentreCollecte.builder()
                .utilisateur(utilisateur)
                .nom(request.getNomCentre())
                .adresse(request.getAdresseCentre())
                .telephone(request.getTelephoneCentre())
                .emailContact(request.getEmailContact())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .region(request.getRegion())
                .province(request.getProvince())
                .ville(request.getVille())
                .actif(true)
                .build();
        centreCollecteRepository.save(centre);
    }
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
            );

            Utilisateur utilisateur = (Utilisateur) authentication.getPrincipal();

            // Update last login
            utilisateur.setDerniereConnexion(LocalDateTime.now());
            utilisateurRepository.save(utilisateur);

            String token = jwtService.generateToken(utilisateur);

            return AuthResponse.builder()
                    .token(token)
                    .email(utilisateur.getEmail())
                    .nom(utilisateur.getNom())
                    .prenom(utilisateur.getPrenom())
                    .role(utilisateur.getRole())
                    .message("Connexion réussie")
                    .success(true)
                    .build();
        } catch (Exception e) {
            throw new UnauthorizedException("Email ou mot de passe incorrect");
        }
    }
}
