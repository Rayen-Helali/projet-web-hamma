package tn.univ.agencelocation.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.*;
import tn.univ.agencelocation.service.LocationService;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    // ----- Lecture -----

    @GetMapping
    public List<Location> lister() {
        return locationService.lister();
    }

    @GetMapping("/{id}")
    public Location consulter(@PathVariable Long id) {
        return locationService.trouver(id);
    }

    @GetMapping("/{id}/paiements")
    public List<Paiement> paiements(@PathVariable Long id) {
        return locationService.paiementsDeLaLocation(id);
    }

    @GetMapping("/recherche")
    public List<Location> rechercher(@RequestParam String statut) {
        return locationService.rechercherParStatut(statut);
    }

    // ----- Ecriture -----

    // Louer une voiture : POST /api/locations?clientId=1&voitureId=2&dateDebut=2026-12-20&dateFin=2026-12-25
    @PostMapping
    public ResponseEntity<Location> louer(
            @RequestParam Long clientId,
            @RequestParam Long voitureId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        Location cree = locationService.louer(clientId, voitureId, dateDebut, dateFin);
        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    // Modifier les dates : le corps JSON contient dateDebut et dateFin
    @PutMapping("/{id}")
    public Location modifier(@PathVariable Long id, @RequestBody Location location) {
        return locationService.modifier(id, location);
    }

    // Rendre la voiture : la location passe a TERMINEE
    @PutMapping("/{id}/terminer")
    public Location terminer(@PathVariable Long id) {
        return locationService.terminer(id);
    }

    // Annuler la location : elle passe a ANNULEE
    @PutMapping("/{id}/annuler")
    public Location annuler(@PathVariable Long id) {
        return locationService.annuler(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        locationService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
