package felixDEV.fasoSang.service;

import felixDEV.fasoSang.dto.request.DonRequest;
import felixDEV.fasoSang.dto.response.DonResponse;
import felixDEV.fasoSang.dto.response.DonStatistiqueResponse;
import felixDEV.fasoSang.exception.InvalidDonException;
import felixDEV.fasoSang.exception.ResourceNotFoundException;
import felixDEV.fasoSang.model.Campagne;
import felixDEV.fasoSang.model.CentreCollecte;
import felixDEV.fasoSang.model.Don;
import felixDEV.fasoSang.model.Donneur;
import felixDEV.fasoSang.model.enums.GroupeSanguin;
import felixDEV.fasoSang.model.enums.StatutDon;
import felixDEV.fasoSang.repository.CampagneRepository;
import felixDEV.fasoSang.repository.CentreCollecteRepository;
import felixDEV.fasoSang.repository.DonRepository;
import felixDEV.fasoSang.repository.DonneurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
// CORRECTION: transaction en lecture par defaut pour permettre le chargement
// des relations LAZY pendant le mapping vers les DTO (open-in-view=false).
@Transactional(readOnly = true)
public class DonService {

    private final DonRepository donRepository;
    private final DonneurRepository donneurRepository;
    private final CentreCollecteRepository centreCollecteRepository;
    private final CampagneRepository campagneRepository;

    // ====== CRUD ======

    /**
     * Enregistre un nouveau don avec validation des règles métier
     */
    @Transactional
    public DonResponse createDon(DonRequest request) {
        // 1. Vérifier que le donneur existe
        Donneur donneur = donneurRepository.findById(request.getDonneurId())
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé avec l'ID: " + request.getDonneurId()));

        // 2. Vérifier que le centre existe
        CentreCollecte centre = centreCollecteRepository.findById(request.getCentreId())
                .orElseThrow(() -> new ResourceNotFoundException("Centre non trouvé avec l'ID: " + request.getCentreId()));

        // 3. Vérifier les règles médicales
        validateDonMedicalRules(donneur);

        // 4. Vérifier la campagne si elle est spécifiée
        Campagne campagne = null;
        if (request.getCampagneId() != null) {
            campagne = campagneRepository.findById(request.getCampagneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Campagne non trouvée avec l'ID: " + request.getCampagneId()));
        }

        // 5. Créer le don
        Don don = Don.builder()
                .donneur(donneur)
                .centre(centre)
                .campagne(campagne)
                .dateDon(request.getDateDon() != null ? request.getDateDon() : LocalDateTime.now())
                .volumeMl(request.getVolumeMl() != null ? request.getVolumeMl() : 450)
                .pressionSystolique(request.getPressionSystolique())
                .pressionDiastolique(request.getPressionDiastolique())
                .pouls(request.getPouls())
                .temperature(request.getTemperature())
                .tauxHemoglobine(request.getTauxHemoglobine())
                .observations(request.getObservations())
                .effetsSecondaires(request.getEffetsSecondaires())
                .statut(request.getStatut() != null ? request.getStatut() : StatutDon.REALISE)
                .build();

        don = donRepository.save(don);

        // 6. Mettre à jour le donneur (dernier don, disponibilité)
        updateDonneurAfterDon(donneur);

        return mapToResponse(don);
    }

    /**
     * Valide les règles médicales avant un don
     */
    private void validateDonMedicalRules(Donneur donneur) {
        // CORRECTION: donneur.getAge() (Integer) pouvait être null => NullPointerException.
        // On recalcule l'âge exact à partir de la date de naissance.
        int age = computeAge(donneur);

        // Règle 1: Âge minimum 18 ans
        if (age < 18) {
            throw new InvalidDonException("Le donneur doit avoir au moins 18 ans (âge actuel: " + age + " ans)");
        }

        // Règle 2: Âge maximum (généralement 65 ans)
        if (age > 65) {
            throw new InvalidDonException("Le donneur ne doit pas dépasser 65 ans (âge actuel: " + age + " ans)");
        }

        // Règle 3: Poids minimum 50 kg
        if (donneur.getPoids().doubleValue() < 50) {
            throw new InvalidDonException("Le donneur doit peser au moins 50 kg (poids actuel: " + donneur.getPoids() + " kg)");
        }

        // Règle 4: Délai minimum de 3 mois entre deux dons
        if (donneur.getDernierDon() != null) {
            LocalDate dateLimite = donneur.getDernierDon().plusMonths(3);
            if (LocalDate.now().isBefore(dateLimite)) {
                throw new InvalidDonException("Le donneur doit attendre 3 mois entre deux dons. Prochain don possible le: " +
                        dateLimite.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }

        // Règle 5: Le donneur doit être disponible
        if (!donneur.isDisponible()) {
            throw new InvalidDonException("Le donneur n'est pas disponible pour un don");
        }
    }

    /**
     * Met à jour le donneur après un don
     */
    private void updateDonneurAfterDon(Donneur donneur) {
        LocalDate today = LocalDate.now();
        donneur.setDernierDon(today);
        donneur.setProchainDon(today.plusMonths(3));
        donneur.setDisponible(false); // Disponible seulement après 3 mois
        donneurRepository.save(donneur);
    }

    /**
     * Récupère tous les dons
     */
    public List<DonResponse> getAllDons() {
        return donRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère un don par son ID
     */
    public DonResponse getDonById(Long id) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        return mapToResponse(don);
    }

    /**
     * Récupère tous les dons d'un donneur
     */
    public List<DonResponse> getDonsByDonneur(Long donneurId) {
        return donRepository.findByDonneurId(donneurId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les dons d'un centre
     */
    public List<DonResponse> getDonsByCentre(Long centreId) {
        return donRepository.findByCentreId(centreId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les dons d'une campagne
     */
    public List<DonResponse> getDonsByCampagne(Long campagneId) {
        return donRepository.findByCampagneId(campagneId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les dons d'un donneur par statut
     */
    public List<DonResponse> getDonsByDonneurAndStatut(Long donneurId, StatutDon statut) {
        return donRepository.findByDonneurIdAndStatut(donneurId, statut).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour un don
     */
    @Transactional
    public DonResponse updateDon(Long id, DonRequest request) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));

        // Mettre à jour les champs modifiables
        if (request.getVolumeMl() != null) {
            don.setVolumeMl(request.getVolumeMl());
        }
        if (request.getPressionSystolique() != null) {
            don.setPressionSystolique(request.getPressionSystolique());
        }
        if (request.getPressionDiastolique() != null) {
            don.setPressionDiastolique(request.getPressionDiastolique());
        }
        if (request.getPouls() != null) {
            don.setPouls(request.getPouls());
        }
        if (request.getTemperature() != null) {
            don.setTemperature(request.getTemperature());
        }
        if (request.getTauxHemoglobine() != null) {
            don.setTauxHemoglobine(request.getTauxHemoglobine());
        }
        if (request.getObservations() != null) {
            don.setObservations(request.getObservations());
        }
        if (request.getEffetsSecondaires() != null) {
            don.setEffetsSecondaires(request.getEffetsSecondaires());
        }
        if (request.getStatut() != null) {
            don.setStatut(request.getStatut());
        }

        don = donRepository.save(don);
        return mapToResponse(don);
    }

    /**
     * Met à jour le statut d'un don
     */
    @Transactional
    public DonResponse updateStatut(Long id, StatutDon statut, String validePar) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));

        don.setStatut(statut);

        if (statut == StatutDon.REALISE) {
            don.setDateValidation(LocalDateTime.now());
            don.setValidePar(validePar);

            // Si le don est validé, mettre à jour le donneur
            if (don.getDonneur() != null) {
                updateDonneurAfterDon(don.getDonneur());
            }
        }

        don = donRepository.save(don);
        return mapToResponse(don);
    }

    /**
     * Supprime un don
     */
    @Transactional
    public void deleteDon(Long id) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        donRepository.delete(don);
    }

    // ====== Statistiques ======

    /**
     * Récupère les statistiques de dons
     */
    public DonStatistiqueResponse getDonStatistiques(Long donneurId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime debutMois = LocalDateTime.of(now.getYear(), now.getMonth(), 1, 0, 0);
        LocalDateTime debutSemaine = now.minusDays(7);
        LocalDateTime debutJour = LocalDateTime.of(now.getYear(), now.getMonth(), now.getDayOfMonth(), 0, 0);

        // Statistiques générales
        long totalDons = donRepository.countByStatut(StatutDon.REALISE);
        long donsCeMois = donRepository.countDonsBetween(debutMois, now);
        long donsCetteSemaine = donRepository.countDonsBetween(debutSemaine, now);
        long donsAujourdhui = donRepository.countDonsBetween(debutJour, now);

        // Par statut
        long donsRealises = donRepository.countByStatut(StatutDon.REALISE);
        long donsAnnules = donRepository.countByStatut(StatutDon.ANNULE);
        long donsReportes = donRepository.countByStatut(StatutDon.REPORTE);
        long donsEnAttente = donRepository.countByStatut(StatutDon.EN_ATTENTE);

        // Par groupe sanguin
        List<Object[]> groupeCounts = donRepository.countDonsByGroupeSanguin();
        Map<String, Long> donsParGroupe = new HashMap<>();
        for (Object[] result : groupeCounts) {
            GroupeSanguin groupe = (GroupeSanguin) result[0];
            donsParGroupe.put(groupe.getCode(), (Long) result[1]);
        }

        // Évolution mensuelle
        List<Object[]> monthlyCounts = donRepository.countDonsByMonth();
        List<DonStatistiqueResponse.EvolutionMensuelle> evolutionMensuelle = monthlyCounts.stream()
                .map(result -> DonStatistiqueResponse.EvolutionMensuelle.builder()
                        .annee((Integer) result[0])
                        .mois((Integer) result[1])
                        .nombreDons((Long) result[2])
                        .build())
                .collect(Collectors.toList());

        // Statistiques spécifiques au donneur (si donneurId fourni)
        Long totalDonsDonneur = null;
        LocalDateTime dernierDon = null;
        Boolean peutDonner = null;
        LocalDateTime prochainDonPossible = null;

        if (donneurId != null) {
            totalDonsDonneur = donRepository.countByDonneurIdAndStatut(donneurId, StatutDon.REALISE);

            List<Don> dernierDons = donRepository.findLastDonByDonneurId(donneurId);
            if (!dernierDons.isEmpty()) {
                dernierDon = dernierDons.get(0).getDateDon();
                prochainDonPossible = dernierDon.plusMonths(3);
                peutDonner = prochainDonPossible.isBefore(now);
            } else {
                peutDonner = true;
            }
        }

        return DonStatistiqueResponse.builder()
                .totalDons(totalDons)
                .donsCeMois(donsCeMois)
                .donsCetteSemaine(donsCetteSemaine)
                .donsAujourdhui(donsAujourdhui)
                .donsRealises(donsRealises)
                .donsAnnules(donsAnnules)
                .donsReportes(donsReportes)
                .donsEnAttente(donsEnAttente)
                .donsParGroupeSanguin(donsParGroupe)
                .evolutionMensuelle(evolutionMensuelle)
                .totalDonsDonneur(totalDonsDonneur)
                .dernierDon(dernierDon)
                .peutDonner(peutDonner)
                .prochainDonPossible(prochainDonPossible)
                .build();
    }

    /**
     * Vérifie si un donneur peut donner
     */
    public boolean peutDonner(Long donneurId) {
        Donneur donneur = donneurRepository.findById(donneurId)
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé avec l'ID: " + donneurId));

        // Vérifier les règles médicales
        try {
            validateDonMedicalRules(donneur);
            return true;
        } catch (InvalidDonException e) {
            return false;
        }
    }

    /**
     * Récupère les motifs pour lesquels un donneur ne peut pas donner
     */
    public Map<String, String> getMotifsIndisponibilite(Long donneurId) {
        Donneur donneur = donneurRepository.findById(donneurId)
                .orElseThrow(() -> new ResourceNotFoundException("Donneur non trouvé avec l'ID: " + donneurId));

        Map<String, String> motifs = new LinkedHashMap<>();
        int age = computeAge(donneur);

        if (age < 18) {
            motifs.put("age", "Âge minimum requis: 18 ans (actuel: " + age + " ans)");
        }
        if (age > 65) {
            motifs.put("age_max", "Âge maximum: 65 ans (actuel: " + age + " ans)");
        }
        if (donneur.getPoids().doubleValue() < 50) {
            motifs.put("poids", "Poids minimum requis: 50 kg (actuel: " + donneur.getPoids() + " kg)");
        }
        if (!donneur.isDisponible()) {
            motifs.put("disponibilite", "Le donneur n'est pas disponible");
        }
        if (donneur.getDernierDon() != null) {
            LocalDate dateLimite = donneur.getDernierDon().plusMonths(3);
            if (LocalDate.now().isBefore(dateLimite)) {
                motifs.put("delai", "Délai de 3 mois entre les dons. Prochain don possible le: " +
                        dateLimite.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }

        return motifs;
    }

    private int computeAge(Donneur donneur) {
        if (donneur.getDateNaissance() != null) {
            return java.time.Period.between(donneur.getDateNaissance(), LocalDate.now()).getYears();
        }
        return donneur.getAge() != null ? donneur.getAge() : 0;
    }

    // ====== Mapping ======

    /**
     * Convertit un Don en DonResponse
     */
    private DonResponse mapToResponse(Don don) {
        return DonResponse.builder()
                .id(don.getId())
                .donneurId(don.getDonneur().getId())
                .donneurNom(don.getDonneur().getUtilisateur().getNom())
                .donneurPrenom(don.getDonneur().getUtilisateur().getPrenom())
                .groupeSanguin(don.getDonneur().getGroupeSanguin())
                .donneurEmail(don.getDonneur().getUtilisateur().getEmail())
                .centreId(don.getCentre().getId())
                .centreNom(don.getCentre().getNom())
                .campagneId(don.getCampagne() != null ? don.getCampagne().getId() : null)
                .campagneTitre(don.getCampagne() != null ? don.getCampagne().getTitre() : null)
                .dateDon(don.getDateDon())
                .volumeMl(don.getVolumeMl())
                .pressionSystolique(don.getPressionSystolique())
                .pressionDiastolique(don.getPressionDiastolique())
                .pouls(don.getPouls())
                .temperature(don.getTemperature())
                .tauxHemoglobine(don.getTauxHemoglobine())
                .observations(don.getObservations())
                .effetsSecondaires(don.getEffetsSecondaires())
                .statut(don.getStatut())
                .validePar(don.getValidePar())
                .dateValidation(don.getDateValidation())
                .dateCreation(don.getDateCreation())
                .build();
    }
}
