package tn.univ.agencelocation.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.univ.agencelocation.model.Location;
import tn.univ.agencelocation.model.Paiement;
import tn.univ.agencelocation.repository.LocationRepository;
import tn.univ.agencelocation.repository.PaiementRepository;

@Service
@Transactional
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final LocationRepository locationRepository;

    public PaiementService(PaiementRepository paiementRepository, LocationRepository locationRepository) {
        this.paiementRepository = paiementRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<Paiement> getAllPaiements() {
        return paiementRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Paiement getPaiementById(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"paiement introuvable avec l'id : " + id));
    }

    @Transactional(readOnly = true)
    public List<Paiement>getPaiementsByLocation(Long locationId) {
        if (!locationRepository.existsById(locationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"location introuvable avec l'id : " + locationId);
        }
        return paiementRepository.findByLocationId(locationId);
    }

    @Transactional(readOnly = true)
    public List<Paiement> getPaiementsByMode(String modePaiement) {
        return paiementRepository.findByModePaiement(modePaiement.trim());
    }

    public Paiement createPaiement(Paiement paiement) {
        if (paiement.getLocation() == null || paiement.getLocation().getId() == null
                || paiement.getMontant() <= 0
                || paiement.getModePaiement() == null || paiement.getModePaiement().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location, montant positif et mode de paiement sont obligatoires");
        }
        Long locationId = paiement.getLocation().getId();
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location introuvable avec l'id : " + locationId));

        double totalDejaPaye = paiementRepository.findByLocationId(locationId)
                .stream()
                .mapToDouble(Paiement::getMontant)
                .sum();

        if (totalDejaPaye + paiement.getMontant() > location.getPrixTotal() + 0.001) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le montant dépasse le prix total de la location");
        }

        paiement.setLocation(location);
        paiement.setModePaiement(paiement.getModePaiement().trim().toUpperCase());
        if (paiement.getDatePaiement() == null) {
            paiement.setDatePaiement(LocalDate.now());
        }
        return paiementRepository.save(paiement);
    }

    public Paiement updatePaiement(Long id, Paiement details) {
        Paiement existing = getPaiementById(id);
        if (details.getMontant() <= 0 || details.getModePaiement() == null || details.getModePaiement().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Montant positif et mode de paiement sont obligatoires");
        }
        existing.setMontant(details.getMontant());
        existing.setModePaiement(details.getModePaiement().trim().toUpperCase());
        if (details.getDatePaiement() != null) {
            existing.setDatePaiement(details.getDatePaiement());
        }
        return paiementRepository.save(existing);
    }

    public void deletePaiement(Long id) {
        Paiement existing = getPaiementById(id);
        paiementRepository.delete(existing);
    }
}