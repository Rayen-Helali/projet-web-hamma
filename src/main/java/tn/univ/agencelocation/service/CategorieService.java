package tn.univ.agencelocation.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.univ.agencelocation.model.Categorie;
import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.repository.CategorieRepository;
import tn.univ.agencelocation.repository.VoitureRepository;

@Service
@Transactional
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final VoitureRepository voitureRepository;

    public CategorieService(CategorieRepository categorieRepository, VoitureRepository voitureRepository) {
        this.categorieRepository = categorieRepository;
        this.voitureRepository = voitureRepository;
    }

    @Transactional(readOnly = true)
    public List<Categorie> getAllCategories() {
        return categorieRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categorie getCategorieById(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable avec l'id : " + id));
    }

    @Transactional(readOnly = true)
    public Categorie getCategorieByNom(String nom) {
        return categorieRepository.findByNom(nom.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable avec le nom : " + nom));
    }

    @Transactional(readOnly = true)
    public List<Voiture> getVoituresByCategorie(Long categorieId) {
        getCategorieById(categorieId);
        return voitureRepository.findByCategorieId(categorieId);
    }

    public Categorie createCategorie(Categorie categorie) {
        if (categorie.getNom() == null || categorie.getNom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom de la catégorie est obligatoire");
        }
        String nomPropre = categorie.getNom().trim();
        if (categorieRepository.existsByNom(nomPropre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette catégorie existe déjà");
        }
        categorie.setNom(nomPropre);
        return categorieRepository.save(categorie);
    }

    public Categorie updateCategorie(Long id, Categorie details) {
        Categorie existing = getCategorieById(id);
        if (details.getNom() == null || details.getNom().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom de la catégorie est obligatoire");
        }
        String nomPropre = details.getNom().trim();
        if (!existing.getNom().equalsIgnoreCase(nomPropre) && categorieRepository.existsByNom(nomPropre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Une autre categorie porte deja ce nom");
        }
        existing.setNom(nomPropre);
        existing.setDescription(details.getDescription());
        return categorieRepository.save(existing);
    }

    public void deleteCategorie(Long id) {
        Categorie existing = getCategorieById(id);
        if (!voitureRepository.findByCategorieId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer la catégorie car des voitures y sont rattachées");
        }
        categorieRepository.delete(existing);
    }
}