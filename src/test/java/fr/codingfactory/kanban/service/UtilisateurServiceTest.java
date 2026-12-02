package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UtilisateurServiceTest {

    private UtilisateurRepository repository;
    private UtilisateurService service;

    @BeforeEach
    void setUp() {
        repository = mock(UtilisateurRepository.class);
        service = new UtilisateurService(repository);
    }

    @Test
    void creer_lanceException_siEmailExisteDeja() {
        // Arrange
        when(repository.existsByEmailIgnoreCase("alice@kanban.fr")).thenReturn(true);

        // Act + Assert
        KanbanException ex = assertThrows(KanbanException.class,
                () -> service.creer("Alice", "alice@kanban.fr"));
        assertTrue(ex.getMessage().contains("alice@kanban.fr"));
        verify(repository, never()).save(any());
    }

    @Test
    void creer_sauvegardeUtilisateur_siEmailInexistant_etNormaliseEmail() {
        // Arrange
        when(repository.existsByEmailIgnoreCase("alice@kanban.fr")).thenReturn(false);
        // Le repository renverra l'instance passée (avec id potentiellement null)
        when(repository.save(any(Utilisateur.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Utilisateur cree = service.creer("Alice", "AlIce@Kanban.fr");

        // Assert: capture l'entité sauvegardée
        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(repository).save(captor.capture());
        Utilisateur sauvegarde = captor.getValue();
        assertEquals("Alice", sauvegarde.getNom());
        assertEquals("alice@kanban.fr", sauvegarde.getEmail());

        // Et la valeur retournée par le service est cohérente
        assertNotNull(cree);
        assertEquals("alice@kanban.fr", cree.getEmail());
    }

    @Test
    void lister_retourneTousLesUtilisateurs() {
        // Arrange
        List<Utilisateur> liste = List.of(
                new Utilisateur("Alice", "alice@kanban.fr"),
                new Utilisateur("Bob", "bob@kanban.fr")
        );
        when(repository.findAll()).thenReturn(liste);

        // Act
        List<Utilisateur> resultat = service.lister();

        // Assert
        assertEquals(2, resultat.size());
        assertEquals("Alice", resultat.get(0).getNom());
        assertEquals("Bob", resultat.get(1).getNom());
        verify(repository).findAll();
    }
}
