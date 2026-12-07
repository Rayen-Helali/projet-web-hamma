package tn.univ.agencelocation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.*;
import tn.univ.agencelocation.service.CategorieService;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    // ----- CRUD -----

    @GetMapping
    public List<Categorie> lister() {
        return categorieService.lister();
    }

    @GetMapping("/{id}")
    public Categorie consulter(@PathVariable Long id) {
        return categorieService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<Categorie> ajouter(@RequestBody Categorie categorie) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categorieService.ajouter(categorie));
    }

    @PutMapping("/{id}")
    public Categorie modifier(@PathVariable Long id, @RequestBody Categorie categorie) {
        return categorieService.modifier(id, categorie);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        categorieService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Associations -----

    @GetMapping("/{id}/voitures")
    public List<Voiture> voitures(@PathVariable Long id) {
        return categorieService.voituresDeLaCategorie(id);
    }
}
