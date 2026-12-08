package tn.univ.agencelocation.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.univ.agencelocation.model.Agence;
import tn.univ.agencelocation.model.Categorie;
import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.repository.AgenceRepository;
import tn.univ.agencelocation.repository.CategorieRepository;
import tn.univ.agencelocation.repository.LocationRepository;
import tn.univ.agencelocation.repository.VoitureRepository;
import tn.univ.agencelocation.model.Location;

@Service
@Transactional
public class VoitureService {

    private final VoitureRepository voitureRepository;
    private final AgenceRepository agenceRepository;
    private final CategorieRepository categorieRepository;
    private final LocationRepository locationRepository;

    public VoitureService(
            VoitureRepository voitureRepository,
            AgenceRepository agenceRepository,
            CategorieRepository categorieRepository,
            LocationRepository locationRepository) {
        this.voitureRepository = voitureRepository;
        this.agenceRepository = agenceRepository;
        this.categorieRepository = categorieRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<Voiture> getAllVoitures() {
        return voitureRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Voiture getVoitureById(Long id) {
        return voitureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voiture introuvable avec l'id : " + id));
    }

    @Transactional(readOnly = true)
    public Voiture getVoitureByImmatriculation(String immatriculation) {
        return voitureRepository.findByImmatriculation(immatriculation.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voiture introuvable avec l'immatriculation : " + immatriculation));
    }

    @Transactional(readOnly = true)
    public List<Voiture> getVoituresDisponibles() {
        return voitureRepository.findByDisponibleTrue();
    }

    @Transactional(readOnly = true)
    public List<Voiture> getVoituresDisponiblesParAgence(Long agenceId) {
        if (!agenceRepository.existsById(agenceId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Agence introuvable avec l'id : " + agenceId);
        }
        return voitureRepository.findByAgenceId(agenceId);
    }

    @Transactional(readOnly = true)
    public List<Voiture> searchVoituresByMarque(String marque) {
        return voitureRepository.findByMarque(marque);
    }

    public Voiture createVoiture(Voiture voiture) {
        validerDonneesVoiture(voiture);
        String immat = voiture.getImmatriculation().trim();
        if (voitureRepository.existsByImmatriculation(immat)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une voiture avec cette immatriculation existe déjà");
        }
        Long agenceId = voiture.getAgence().getId();
        Long categorieId = voiture.getCategorie().getId();
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agence introuvable avec l'id : " + agenceId));
        Categorie categorie = categorieRepository.findById(categorieId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable avec l'id : " + categorieId));

        voiture.setImmatriculation(immat);
        voiture.setAgence(agence);
        voiture.setCategorie(categorie);
        voiture.setDisponible(true);
        return voitureRepository.save(voiture);
    }

    public Voiture updateVoiture(Long id, Voiture details) {
        Voiture existing = getVoitureById(id);
        validerDonneesVoiture(details);
        String immat = details.getImmatriculation().trim();
        if (!existing.getImmatriculation().equalsIgnoreCase(immat) && voitureRepository.existsByImmatriculation(immat)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette immatriculation est déjà utilisée par une autre voiture");
        }
        Long agenceId = details.getAgence().getId();
        Long categorieId = details.getCategorie().getId();
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agence introuvable avec l'id : " + agenceId));
        Categorie categorie = categorieRepository.findById(categorieId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable avec l'id : " + categorieId));

        existing.setImmatriculation(immat);
        existing.setMarque(details.getMarque().trim());
        existing.setModele(details.getModele().trim());
        existing.setAnnee(details.getAnnee());
        existing.setPrixParJour(details.getPrixParJour());
        existing.setDisponible(details.isDisponible());
        existing.setAgence(agence);
        existing.setCategorie(categorie);
        return voitureRepository.save(existing);
    }

    public void deleteVoiture(Long id) {
        Voiture existing = getVoitureById(id);
        if (!locationRepository.findByVoitureId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer la voiture car elle a un historique de locations");
        }
        voitureRepository.delete(existing);
    }

    private void validerDonneesVoiture(Voiture voiture) {
        if (voiture.getImmatriculation() == null || voiture.getImmatriculation().isBlank()
                || voiture.getMarque() == null || voiture.getMarque().isBlank()
                || voiture.getModele() == null || voiture.getModele().isBlank()
                || voiture.getPrixParJour() <= 0
                || voiture.getAgence() == null || voiture.getAgence().getId() == null
                || voiture.getCategorie() == null || voiture.getCategorie().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Données de la voiture invalides ou incomplètes");
        }
    }

    @Transactional(readOnly = true)
    public List<Location> getLocationsByVoiture(Long voitureId) {
        if (!voitureRepository.existsById(voitureId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Voiture introuvable avec l'id : " + voitureId
            );
        }

        return locationRepository.findByVoitureId(voitureId);
    }

    @Transactional(readOnly = true)
    public List<Voiture> getVoituresByPrixMax(double max) {
        if (max <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le prix maximum doit être positif"
            );
        }

        return voitureRepository.findByPrixParJourLessThanEqual(max);
    }
}