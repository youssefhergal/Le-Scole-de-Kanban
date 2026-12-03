package fr.codingfactory.kanban.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UtilisateurTest {

    @Test
    void constructeur_valide_normaliseEmailEnMinuscules() {
        Utilisateur u = new Utilisateur("Alice", "AlIce@Kanban.FR");
        assertEquals("alice@kanban.fr", u.getEmail());
        assertEquals("Alice", u.getNom());
    }

    @Test
    void constructeur_refuseNomVide() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new Utilisateur("  ", "alice@kanban.fr"));
        assertTrue(ex.getMessage().contains("nom") || ex.getMessage().contains("vide"));
    }

    @Test
    void constructeur_refuseEmailInvalide() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> new Utilisateur("Alice", "alice.kanban.fr"));
        assertTrue(ex1.getMessage().toLowerCase().contains("email"));

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> new Utilisateur("Alice", null));
        assertTrue(ex2.getMessage().toLowerCase().contains("email"));
    }

    @Test
    void toString_formateNomEtEmail() {
        Utilisateur u = new Utilisateur("Bob", "bob@kanban.fr");
        assertEquals("Bob <bob@kanban.fr>", u.toString());
    }
}
