
package tn.univ.agencelocation.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.model.Location;
import tn.univ.agencelocation.service.VoitureService;

@RestController
@RequestMapping("/api/voitures")
public class VoitureController {

    private final VoitureService voitureService;

    public VoitureController(VoitureService voitureService) {
        this.voitureService = voitureService;
    }

    @GetMapping
    public List<Voiture> lister() {
        return voitureService.getAllVoitures();
    }

    @GetMapping("/{id}")
    public Voiture consulter(@PathVariable Long id) {
        return voitureService.getVoitureById(id);
    }

    @PostMapping
    public ResponseEntity<Voiture> ajouter(@RequestBody Voiture voiture) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voitureService.createVoiture(voiture));
    }

    @PutMapping("/{id}")
    public Voiture modifier(@PathVariable Long id,
                            @RequestBody Voiture voiture) {
        return voitureService.updateVoiture(id, voiture);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        voitureService.deleteVoiture(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/locations")
    public List<Location> locations(@PathVariable Long id) {
        return voitureService.getLocationsByVoiture(id);
    }

    @GetMapping("/disponibles")
    public List<Voiture> disponibles() {
        return voitureService.getVoituresDisponibles();
    }

    @GetMapping("/recherche")
    public List<Voiture> rechercher(@RequestParam String marque) {
        return voitureService.searchVoituresByMarque(marque);
    }

    @GetMapping("/prix")
    public List<Voiture> prixMax(@RequestParam double max) {
        return voitureService.getVoituresByPrixMax(max);
    }
}
