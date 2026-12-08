package tn.univ.agencelocation.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.univ.agencelocation.model.Client;
import tn.univ.agencelocation.model.Location;
import tn.univ.agencelocation.repository.ClientRepository;
import tn.univ.agencelocation.repository.LocationRepository;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final LocationRepository locationRepository;

    public ClientService(ClientRepository clientRepository, LocationRepository locationRepository) {
        this.clientRepository = clientRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable avec l'id : " + id));
    }

    @Transactional(readOnly = true)
    public Client getClientByEmail(String email) {
        return clientRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable avec l'email : " + email));
    }

    @Transactional(readOnly = true)
    public Client getClientByNumeroPermis(String numeroPermis) {
        return clientRepository.findByNumeroPermis(numeroPermis.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable avec le permis : " + numeroPermis));
    }

    @Transactional(readOnly = true)
    public List<Client> searchClientsByNom(String nom) {
        return clientRepository.findByNomContainingIgnoreCase(nom);
    }

    @Transactional(readOnly = true)
    public List<Location> getLocationsByClient(Long clientId) {
        getClientById(clientId);
        return locationRepository.findByClientId(clientId);
    }

    public Client createClient(Client client) {
        if (client.getNom() == null || client.getNom().isBlank()
                || client.getPrenom() == null || client.getPrenom().isBlank()
                || client.getEmail() == null || client.getEmail().isBlank()
                || client.getNumeroPermis() == null || client.getNumeroPermis().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom, prénom, email et numéro de permis sont obligatoires");
        }
        String email = client.getEmail().trim();
        String permis = client.getNumeroPermis().trim();
        if (clientRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un client avec cet email existe déjà");
        }
        if (clientRepository.existsByNumeroPermis(permis)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un client avec ce numéro de permis existe déjà");
        }
        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setEmail(email);
        client.setNumeroPermis(permis);
        return clientRepository.save(client);
    }

    public Client updateClient(Long id, Client details) {
        Client existing = getClientById(id);
        if (details.getNom() == null || details.getNom().isBlank()
                || details.getPrenom() == null || details.getPrenom().isBlank()
                || details.getEmail() == null || details.getEmail().isBlank()
                || details.getNumeroPermis() == null || details.getNumeroPermis().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom, prénom, email et numéro de permis sont obligatoires");
        }
        String email = details.getEmail().trim();
        String permis = details.getNumeroPermis().trim();
        if (!existing.getEmail().equalsIgnoreCase(email) && clientRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet email est déjà utilisé par un autre client");
        }
        if (!existing.getNumeroPermis().equalsIgnoreCase(permis) && clientRepository.existsByNumeroPermis(permis)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro de permis est déjà utilisé par un autre client");
        }
        existing.setNom(details.getNom().trim());
        existing.setPrenom(details.getPrenom().trim());
        existing.setEmail(email);
        existing.setTelephone(details.getTelephone());
        existing.setNumeroPermis(permis);
        return clientRepository.save(existing);
    }

    public void deleteClient(Long id) {
        Client existing = getClientById(id);
        if (!locationRepository.findByClientId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer le client car il a des locations");
        }
        clientRepository.delete(existing);
    }
}