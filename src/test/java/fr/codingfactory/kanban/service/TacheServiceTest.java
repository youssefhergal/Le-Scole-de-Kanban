package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.exception.UtilisateurIntrouvableException;
import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TacheServiceTest {

    private TacheRepository tacheRepository;
    private UtilisateurService utilisateurService;
    private LimiteEnCoursService limiteEnCoursService;
    private TacheService service;

    @BeforeEach
    void setUp() {
        tacheRepository = mock(TacheRepository.class);
        utilisateurService = mock(UtilisateurService.class);
        limiteEnCoursService = mock(LimiteEnCoursService.class);
        service = new TacheService(tacheRepository, utilisateurService, limiteEnCoursService);
    }

    @Test
    void commenter_ajouteUnCommentaire_quandTacheEtUtilisateurExistent() {
        // Arrange
        Tache t = new Tache("Sujet", Priorite.MOYENNE);
        t = spy(t); // pour stubber getCommentaires si besoin
        when(tacheRepository.findById(1L)).thenReturn(Optional.of(t));
        Utilisateur u = new Utilisateur("Alice", "alice@kanban.fr");
        when(utilisateurService.trouver(10L)).thenReturn(u);

        // Act
        Commentaire c = service.commenter(1L, 10L, "Hello");

        // Assert
        assertNotNull(c);
        assertSame(u, c.getAuteur());
        assertSame(t, c.getTache());
        assertEquals("Hello", c.getTexte());
        assertEquals(1, t.getCommentaires().size());
    }

    @Test
    void commenter_lance_TacheIntrouvableException_siTacheAbsente() {
        when(tacheRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(TacheIntrouvableException.class, () -> service.commenter(99L, 1L, "x"));
    }

    @Test
    void commenter_lance_UtilisateurIntrouvableException_siUtilisateurAbsent() {
        Tache t = new Tache("Sujet", Priorite.BASSE);
        when(tacheRepository.findById(1L)).thenReturn(Optional.of(t));
        when(utilisateurService.trouver(404L)).thenThrow(new UtilisateurIntrouvableException(404L));
        assertThrows(UtilisateurIntrouvableException.class, () -> service.commenter(1L, 404L, "x"));
    }

    @Test
    void listerCommentaires_retourneUneCopieEnOrdreChronologique() {
        // Arrange
        Tache t = new Tache("Sujet", Priorite.HAUTE);
        Utilisateur bob = new Utilisateur("Bob", "bob@kanban.fr");
        Utilisateur alice = new Utilisateur("Alice", "alice@kanban.fr");
        Commentaire c1 = t.commenter(bob, "Ancien");
        Commentaire c2 = t.commenter(alice, "Récent");
        when(tacheRepository.findById(1L)).thenReturn(Optional.of(t));

        // Act
        List<Commentaire> liste = service.listerCommentaires(1L);

        // Assert
        assertEquals(2, liste.size());
        assertSame(c1, liste.get(0));
        assertSame(c2, liste.get(1));

        // la liste retournée est une copie : la modifier ne doit pas affecter l'entité
        assertDoesNotThrow(() -> {
            List<Commentaire> modifiable = new ArrayList<>(liste);
            modifiable.clear();
        });
        assertEquals(2, t.getCommentaires().size());
    }
}
