package tn.univ.agencelocation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.agencelocation.model.Agence;

public interface AgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findByVille(String ville);
    boolean existsByNom(String nom);
}