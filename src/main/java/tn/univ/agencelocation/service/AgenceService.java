package tn.univ.agencelocation.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.univ.agencelocation.model.Agence;
import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.repository.AgenceRepository;
import tn.univ.agencelocation.repository.VoitureRepository;

@Service
@Transactional
public class AgenceService {

    private final AgenceRepository agenceRepository;
    private final VoitureRepository voitureRepository;

    public AgenceService(AgenceRepository agenceRepository, VoitureRepository voitureRepository) {
        this.agenceRepository = agenceRepository;
        this.voitureRepository = voitureRepository;
    }

    @Transactional(readOnly = true)
    public List<Agence> getAllAgences() {
        return agenceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Agence getAgenceById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agence introuvable avec l'id : " + id));
    }

    @Transactional(readOnly = true)
    public List<Agence> getAgencesByVille(String ville) {
        return agenceRepository.findByVille(ville);
    }

    @Transactional(readOnly = true)
    public List<Voiture> getVoituresByAgence(Long agenceId) {
        getAgenceById(agenceId);
        return voitureRepository.findByAgenceId(agenceId);
    }

    public Agence createAgence(Agence agence) {
        if (agence.getNom() == null || agence.getNom().isBlank() || agence.getVille() == null || agence.getVille().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom et la ville de l'agence sont obligatoires");
        }
        if (agenceRepository.existsByNom(agence.getNom().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une agence avec ce nom existe déjà");
        }
        agence.setNom(agence.getNom().trim());
        return agenceRepository.save(agence);
    }

    public Agence updateAgence(Long id, Agence details) {
        Agence existing = getAgenceById(id);
        if (details.getNom() == null || details.getNom().isBlank() || details.getVille() == null || details.getVille().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom et la ville de l'agence sont obligatoires");
        }
        String nouveauNom = details.getNom().trim();
        if (!existing.getNom().equalsIgnoreCase(nouveauNom) && agenceRepository.existsByNom(nouveauNom)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une autre agence porte déjà ce nom");
        }
        existing.setNom(nouveauNom);
        existing.setVille(details.getVille().trim());
        existing.setAdresse(details.getAdresse());
        existing.setTelephone(details.getTelephone());
        return agenceRepository.save(existing);
    }

    public void deleteAgence(Long id) {
        Agence existing = getAgenceById(id);
        if (!voitureRepository.findByAgenceId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer l'agence car elle contient des voitures");
        }
        agenceRepository.delete(existing);
    }
}