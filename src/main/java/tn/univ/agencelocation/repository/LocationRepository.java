package tn.univ.agencelocation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.agencelocation.model.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByClientId(Long clientId);
    List<Location> findByVoitureId(Long voitureId);
    List<Location> findByStatut(String statut);
    boolean existsByVoitureIdAndStatut(Long voitureId,String statut);
}