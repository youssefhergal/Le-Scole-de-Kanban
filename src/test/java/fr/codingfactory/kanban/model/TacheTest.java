package fr.codingfactory.kanban.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TacheTest {

    @Test
    void commenter_ajouteUnCommentaire_avecAuteurTexteEtDate() {
        // Arrange
        Tache t = new Tache("Ajouter des commentaires", Priorite.MOYENNE);
        Utilisateur auteur = new Utilisateur("Alice", "alice@kanban.fr");

        // Act
        Commentaire c = t.commenter(auteur, "  Premier!  ");

        // Assert
        assertNotNull(c);
        assertSame(t, c.getTache());
        assertSame(auteur, c.getAuteur());
        assertEquals("Premier!", c.getTexte()); // trim
        assertNotNull(c.getDate());
        List<Commentaire> tous = t.getCommentaires();
        assertEquals(1, tous.size());
        assertSame(c, tous.getFirst());
    }

    @Test
    void getCommentaires_retourneVueNonModifiable() {
        // Arrange
        Tache t = new Tache("Sujet", Priorite.BASSE);
        t.commenter(new Utilisateur("Bob", "bob@kanban.fr"), "ok");

        // Act + Assert
        List<Commentaire> vue = t.getCommentaires();
        assertThrows(UnsupportedOperationException.class, () -> vue.add(vue.getFirst()));
    }

    @Test
    void commenter_refuseTexteNullOuVide() {
        Tache t = new Tache("Sujet", Priorite.HAUTE);
        Utilisateur auteur = new Utilisateur("Chloé", "chloe@kanban.fr");

        assertThrows(IllegalArgumentException.class, () -> t.commenter(auteur, null));
        assertThrows(IllegalArgumentException.class, () -> t.commenter(auteur, "   "));
    }
}
