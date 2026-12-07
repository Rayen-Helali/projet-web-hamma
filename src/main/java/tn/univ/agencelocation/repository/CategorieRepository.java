package tn.univ.agencelocation.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.agencelocation.model.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    Optional<Categorie> findByNom(String nom);
    boolean existsByNom(String nom);
}