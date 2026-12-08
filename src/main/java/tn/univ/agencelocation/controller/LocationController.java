
package tn.univ.agencelocation.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.Location;
import tn.univ.agencelocation.model.Paiement;
import tn.univ.agencelocation.service.LocationService;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public List<Location> lister() {
        return locationService.getAllLocations();
    }

    @GetMapping("/{id}")
    public Location consulter(@PathVariable Long id) {
        return locationService.getLocationById(id);
    }

    @GetMapping("/{id}/paiements")
    public List<Paiement> paiements(@PathVariable Long id) {
        return locationService.getPaiementsByLocation(id);
    }

    @GetMapping("/recherche")
    public List<Location> rechercher(@RequestParam String statut) {
        return locationService.getLocationsByStatut(statut);
    }

    @PostMapping
    public ResponseEntity<Location> louer(
            @RequestParam Long clientId,
            @RequestParam Long voitureId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        Location cree = locationService.louer(
                clientId, voitureId, dateDebut, dateFin
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(cree);
    }

    @PutMapping("/{id}")
    public Location modifier(
            @PathVariable Long id,
            @RequestBody Location location) {
        return locationService.updateLocation(id, location);
    }

    @PutMapping("/{id}/terminer")
    public Location terminer(@PathVariable Long id) {
        return locationService.terminerLocation(id);
    }

    @PutMapping("/{id}/annuler")
    public Location annuler(@PathVariable Long id) {
        return locationService.annuler(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        locationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }
}
