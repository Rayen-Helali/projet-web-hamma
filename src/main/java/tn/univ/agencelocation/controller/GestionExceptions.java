package tn.univ.agencelocation.controller;

import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Traduit les exceptions lancees par les services en codes HTTP.
// Ainsi, aucun controleur n'a besoin d'ecrire de try/catch.
@RestControllerAdvice
public class GestionExceptions {

    // Ressource introuvable -> 404
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> introuvable(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    // Donnee invalide -> 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalide(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    // Regle metier non respectee (conflit avec l'etat des donnees) -> 409
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> conflit(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }
}
