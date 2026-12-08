package tn.univ.agencelocation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.univ.agencelocation.model.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmail(String email);
    Optional<Client> findByNumeroPermis(String numeroPermis);
    boolean existsByEmail(String email);
    boolean existsByNumeroPermis(String numeroPermis);
    List<Client> findByNomContainingIgnoreCase(String nom);
}