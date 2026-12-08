
package tn.univ.agencelocation.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.Categorie;
import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.service.CategorieService;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public List<Categorie> lister() {
        return categorieService.getAllCategories();
    }

    @GetMapping("/{id}")
    public Categorie consulter(@PathVariable Long id) {
        return categorieService.getCategorieById(id);
    }

    @PostMapping
    public ResponseEntity<Categorie> ajouter(@RequestBody Categorie categorie) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categorieService.createCategorie(categorie));
    }

    @PutMapping("/{id}")
    public Categorie modifier(@PathVariable Long id,
                              @RequestBody Categorie categorie) {
        return categorieService.updateCategorie(id, categorie);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        categorieService.deleteCategorie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/voitures")
    public List<Voiture> voitures(@PathVariable Long id) {
        return categorieService.getVoituresByCategorie(id);
    }
}
