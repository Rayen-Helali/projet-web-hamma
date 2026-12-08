package tn.univ.agencelocation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.agencelocation.model.Voiture;

public interface VoitureRepository extends JpaRepository<Voiture, Long> {
    Optional<Voiture> findByImmatriculation(String immatriculation);
    boolean existsByImmatriculation(String immatriculation);
    List<Voiture> findByDisponibleTrue();
    List<Voiture> findByAgenceId(Long agenceId);
    List<Voiture> findByCategorieId(Long categorieId);
    List<Voiture> findByMarque(String marque);
    List<Voiture> findByPrixParJourLessThanEqual(double max);
}