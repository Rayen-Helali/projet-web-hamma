package tn.univ.agencelocation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.agencelocation.model.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByLocationId(Long locationId);
    List<Paiement> findByModePaiement(String modePaiement);
}