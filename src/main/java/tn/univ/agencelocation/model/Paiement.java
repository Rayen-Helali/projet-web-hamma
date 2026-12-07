package tn.univ.agencelocation.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "paiements")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double montant;
    private LocalDate datePaiement;

    @Column(nullable = false, length = 20)
    private String modePaiement;

    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;
}