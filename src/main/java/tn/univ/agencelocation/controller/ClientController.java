
package tn.univ.agencelocation.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.univ.agencelocation.model.Client;
import tn.univ.agencelocation.model.Location;
import tn.univ.agencelocation.service.ClientService;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<Client> lister() {
        return clientService.getAllClients();
    }

    @GetMapping("/{id}")
    public Client consulter(@PathVariable Long id) {
        return clientService.getClientById(id);
    }

    @PostMapping
    public ResponseEntity<Client> ajouter(@RequestBody Client client) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.createClient(client));
    }

    @PutMapping("/{id}")
    public Client modifier(@PathVariable Long id,
                           @RequestBody Client client) {
        return clientService.updateClient(id, client);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/locations")
    public List<Location> locations(@PathVariable Long id) {
        return clientService.getLocationsByClient(id);
    }

    @GetMapping("/recherche")
    public List<Client> rechercher(@RequestParam String nom) {
        return clientService.searchClientsByNom(nom);
    }
}
