package tn.univ.agencelocation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.*;
import tn.univ.agencelocation.service.VoitureService;

@RestController
@RequestMapping("/api/voitures")
public class VoitureController {

    private final VoitureService voitureService;

    public VoitureController(VoitureService voitureService) {
        this.voitureService = voitureService;
    }

    // ----- CRUD -----

    @GetMapping
    public List<Voiture> lister() {
        return voitureService.lister();
    }

    @GetMapping("/{id}")
    public Voiture consulter(@PathVariable Long id) {
        return voitureService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<Voiture> ajouter(@RequestBody Voiture voiture) {
        return ResponseEntity.status(HttpStatus.CREATED).body(voitureService.ajouter(voiture));
    }

    @PutMapping("/{id}")
    public Voiture modifier(@PathVariable Long id, @RequestBody Voiture voiture) {
        return voitureService.modifier(id, voiture);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        voitureService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Associations et recherches -----

    @GetMapping("/{id}/locations")
    public List<Location> locations(@PathVariable Long id) {
        return voitureService.locationsDeLaVoiture(id);
    }

    @GetMapping("/disponibles")
    public List<Voiture> disponibles() {
        return voitureService.listerDisponibles();
    }

    @GetMapping("/recherche")
    public List<Voiture> rechercher(@RequestParam String marque) {
        return voitureService.rechercherParMarque(marque);
    }

    @GetMapping("/prix")
    public List<Voiture> prixMax(@RequestParam double max) {
        return voitureService.rechercherParPrixMax(max);
    }
}
