package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

/**
 * Utilisateur de l'application. Immuable : un record convient.
 */
public record Utilisateur(Long id, String nom, String email) implements Identifiable<Long> {

    public Utilisateur {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur ne peut pas être vide");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide : " + email);
        }
    }

    // Le record génère id() : on fournit aussi getId() pour Identifiable
    @Override
    public Long getId() {
        return id;
    }
}
