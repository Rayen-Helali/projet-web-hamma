package tn.univ.agencelocation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.*;
import tn.univ.agencelocation.service.PaiementService;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    // ----- CRUD -----

    @GetMapping
    public List<Paiement> lister() {
        return paiementService.lister();
    }

    @GetMapping("/{id}")
    public Paiement consulter(@PathVariable Long id) {
        return paiementService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<Paiement> ajouter(@RequestBody Paiement paiement) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paiementService.ajouter(paiement));
    }

    @PutMapping("/{id}")
    public Paiement modifier(@PathVariable Long id, @RequestBody Paiement paiement) {
        return paiementService.modifier(id, paiement);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        paiementService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Recherche -----

    @GetMapping("/recherche")
    public List<Paiement> rechercher(@RequestParam String mode) {
        return paiementService.rechercherParMode(mode);
    }
}
