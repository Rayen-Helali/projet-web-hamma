package tn.univ.agencelocation.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.univ.agencelocation.model.Client;
import tn.univ.agencelocation.model.Location;
import tn.univ.agencelocation.model.Voiture;
import tn.univ.agencelocation.repository.ClientRepository;
import tn.univ.agencelocation.repository.LocationRepository;
import tn.univ.agencelocation.repository.PaiementRepository;
import tn.univ.agencelocation.repository.VoitureRepository;
import tn.univ.agencelocation.model.Paiement;

@Service
@Transactional
public class LocationService {

    private final LocationRepository locationRepository;
    private final ClientRepository clientRepository;
    private final VoitureRepository voitureRepository;
    private final PaiementRepository paiementRepository;

    public LocationService(
            LocationRepository locationRepository,
            ClientRepository clientRepository,
            VoitureRepository voitureRepository,
            PaiementRepository paiementRepository) {
        this.locationRepository = locationRepository;
        this.clientRepository = clientRepository;
        this.voitureRepository = voitureRepository;
        this.paiementRepository = paiementRepository;
    }

    @Transactional(readOnly = true)
    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Location getLocationById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location introuvable avec l'id : " + id));
    }

    @Transactional(readOnly = true)
    public List<Location> getLocationsByStatut(String statut) {
        return locationRepository.findByStatut(statut.trim());
    }

    @Transactional(readOnly = true)
    public List<Location> getLocationsByVoiture(Long voitureId) {
        if (!voitureRepository.existsById(voitureId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Voiture introuvable avec l'id : " + voitureId);
        }
        return locationRepository.findByVoitureId(voitureId);
    }

    public Location createLocation(Location location) {
        if (location.getClient() == null || location.getClient().getId() == null
                || location.getVoiture() == null || location.getVoiture().getId() == null
                || location.getDateDebut() == null || location.getDateFin() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client, voiture, dateDebut et dateFin sont obligatoires");
        }
        if (location.getDateFin().isBefore(location.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de fin ne peut pas être antérieure à la date de début");
        }

        Long clientId = location.getClient().getId();
        Long voitureId = location.getVoiture().getId();

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable avec l'id : " + clientId));
        Voiture voiture = voitureRepository.findById(voitureId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voiture introuvable avec l'id : " + voitureId));

        if (!voiture.isDisponible() || locationRepository.existsByVoitureIdAndStatut(voitureId, "EN_COURS")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette voiture n'est pas disponible pour la location");
        }

        long jours = Math.max(1, ChronoUnit.DAYS.between(location.getDateDebut(), location.getDateFin()));
        double prixTotal = jours * voiture.getPrixParJour();

        location.setClient(client);
        location.setVoiture(voiture);
        location.setPrixTotal(prixTotal);
        location.setStatut("EN_COURS");

        voiture.setDisponible(false);
        voitureRepository.save(voiture);

        return locationRepository.save(location);
    }

    public Location terminerLocation(Long id) {
        Location existing = getLocationById(id);
        if ("TERMINEE".equalsIgnoreCase(existing.getStatut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette location est déjà terminée");
        }
        existing.setStatut("TERMINEE");
        if (existing.getDateFin() == null || existing.getDateFin().isAfter(LocalDate.now())) {
            existing.setDateFin(LocalDate.now());
        }
        Voiture voiture = existing.getVoiture();
        voiture.setDisponible(true);
        voitureRepository.save(voiture);
        return locationRepository.save(existing);
    }

    public Location updateLocation(Long id, Location details) {
        Location existing = getLocationById(id);
        if (details.getDateDebut() == null || details.getDateFin() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dateDebut et dateFin sont obligatoires");
        }
        if (details.getDateFin().isBefore(details.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de fin ne peut pas être antérieure à la date de début");
        }
        long jours = Math.max(1, ChronoUnit.DAYS.between(details.getDateDebut(), details.getDateFin()));
        existing.setDateDebut(details.getDateDebut());
        existing.setDateFin(details.getDateFin());
        existing.setPrixTotal(jours * existing.getVoiture().getPrixParJour());
        if (details.getStatut() != null && !details.getStatut().isBlank()) {
            existing.setStatut(details.getStatut().trim().toUpperCase());
        }
        return locationRepository.save(existing);
    }

    public void deleteLocation(Long id) {
        Location existing = getLocationById(id);
        if (!paiementRepository.findByLocationId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer une location qui possède des paiements");
        }
        if ("EN_COURS".equalsIgnoreCase(existing.getStatut())) {
            Voiture voiture = existing.getVoiture();
            voiture.setDisponible(true);
            voitureRepository.save(voiture);
        }
        locationRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Paiement> getPaiementsByLocation(Long locationId) {
        getLocationById(locationId);
        return paiementRepository.findByLocationId(locationId);
    }

    public Location louer(
            Long clientId,
            Long voitureId,
            LocalDate dateDebut,
            LocalDate dateFin) {

        Location location = new Location();

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client introuvable avec l'id : " + clientId
                ));

        Voiture voiture = voitureRepository.findById(voitureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Voiture introuvable avec l'id : " + voitureId
                ));

        location.setClient(client);
        location.setVoiture(voiture);
        location.setDateDebut(dateDebut);
        location.setDateFin(dateFin);

        return createLocation(location);
    }

    public Location annuler(Long id) {
        Location existing = getLocationById(id);

        if (!"EN_COURS".equalsIgnoreCase(existing.getStatut())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seule une location en cours peut être annulée"
            );
        }

        existing.setStatut("ANNULEE");

        Voiture voiture = existing.getVoiture();
        voiture.setDisponible(true);
        voitureRepository.save(voiture);

        return locationRepository.save(existing);
    }
}