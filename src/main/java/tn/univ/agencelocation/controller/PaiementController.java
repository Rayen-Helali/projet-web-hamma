
package tn.univ.agencelocation.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.Paiement;
import tn.univ.agencelocation.service.PaiementService;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @GetMapping
    public List<Paiement> lister() {
        return paiementService.getAllPaiements();
    }

    @GetMapping("/{id}")
    public Paiement consulter(@PathVariable Long id) {
        return paiementService.getPaiementById(id);
    }

    @PostMapping
    public ResponseEntity<Paiement> ajouter(@RequestBody Paiement paiement) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paiementService.createPaiement(paiement));
    }

    @PutMapping("/{id}")
    public Paiement modifier(@PathVariable Long id,
                             @RequestBody Paiement paiement) {
        return paiementService.updatePaiement(id, paiement);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        paiementService.deletePaiement(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recherche")
    public List<Paiement> rechercher(@RequestParam String mode) {
        return paiementService.getPaiementsByMode(mode);
    }
}
