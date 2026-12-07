package tn.univ.agencelocation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.*;
import tn.univ.agencelocation.service.AgenceService;

@RestController
@RequestMapping("/api/agences")
public class AgenceController {

    private final AgenceService agenceService;

    public AgenceController(AgenceService agenceService) {
        this.agenceService = agenceService;
    }

    // ----- CRUD -----

    @GetMapping
    public List<Agence> lister() {
        return agenceService.lister();
    }

    @GetMapping("/{id}")
    public Agence consulter(@PathVariable Long id) {
        return agenceService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<Agence> ajouter(@RequestBody Agence agence) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agenceService.ajouter(agence));
    }

    @PutMapping("/{id}")
    public Agence modifier(@PathVariable Long id, @RequestBody Agence agence) {
        return agenceService.modifier(id, agence);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        agenceService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Associations et recherches -----

    @GetMapping("/{id}/voitures")
    public List<Voiture> voitures(@PathVariable Long id) {
        return agenceService.voituresDeLAgence(id);
    }

    @GetMapping("/recherche")
    public List<Agence> rechercher(@RequestParam String ville) {
        return agenceService.rechercherParVille(ville);
    }
}
