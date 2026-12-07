package tn.univ.agencelocation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.*;
import tn.univ.agencelocation.service.ClientService;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // ----- CRUD -----

    @GetMapping
    public List<Client> lister() {
        return clientService.lister();
    }

    @GetMapping("/{id}")
    public Client consulter(@PathVariable Long id) {
        return clientService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<Client> ajouter(@RequestBody Client client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.ajouter(client));
    }

    @PutMapping("/{id}")
    public Client modifier(@PathVariable Long id, @RequestBody Client client) {
        return clientService.modifier(id, client);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        clientService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Associations et recherches -----

    @GetMapping("/{id}/locations")
    public List<Location> locations(@PathVariable Long id) {
        return clientService.locationsDuClient(id);
    }

    @GetMapping("/recherche")
    public List<Client> rechercher(@RequestParam String nom) {
        return clientService.rechercherParNom(nom);
    }
}
