
package tn.univ.agencelocation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.Agence;
import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.service.AgenceService;

@RestController
@RequestMapping("/api/agences")
public class AgenceController {

    private final AgenceService agenceService;

    public AgenceController(AgenceService agenceService) {
        this.agenceService = agenceService;
    }

    @GetMapping
    public List<Agence> lister() {
        return agenceService.getAllAgences();
    }

    @GetMapping("/{id}")
    public Agence consulter(@PathVariable Long id) {
        return agenceService.getAgenceById(id);
    }

    @PostMapping
    public ResponseEntity<Agence> ajouter(@RequestBody Agence agence) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agenceService.createAgence(agence));
    }

    @PutMapping("/{id}")
    public Agence modifier(@PathVariable Long id,
                           @RequestBody Agence agence) {
        return agenceService.updateAgence(id, agence);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        agenceService.deleteAgence(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/voitures")
    public List<Voiture> voitures(@PathVariable Long id) {
        return agenceService.getVoituresByAgence(id);
    }

    @GetMapping("/recherche")
    public List<Agence> rechercher(@RequestParam String ville) {
        return agenceService.getAgencesByVille(ville);
    }
}
