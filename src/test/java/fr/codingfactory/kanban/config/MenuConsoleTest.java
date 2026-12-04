package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.service.HistoriqueService;
import fr.codingfactory.kanban.service.LimiteEnCoursService;
import fr.codingfactory.kanban.service.ProjetService;
import fr.codingfactory.kanban.service.RechercheTachesService;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.InvalidDataAccessResourceUsageException;

import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * US-7 : le menu console, avec des services simulés et une saisie préparée.
 */
@ExtendWith(OutputCaptureExtension.class)
class MenuConsoleTest {

    private TacheService tacheService;
    private RechercheTachesService rechercheTachesService;
    private MenuConsole menu;

    @BeforeEach
    void setUp() {
        tacheService = mock(TacheService.class);
        rechercheTachesService = mock(RechercheTachesService.class);
        menu = new MenuConsole(tacheService, mock(UtilisateurService.class), rechercheTachesService,
                mock(ProjetService.class), mock(HistoriqueService.class), mock(LimiteEnCoursService.class),
                mock(DemoKanban.class));
    }

    @Test
    void uneErreurMetier_estAffichee_etLeMenuContinue(CapturedOutput sortie) {
        when(tacheService.faireAvancer(99L)).thenThrow(new TacheIntrouvableException(99L));

        saisir("5", "99", "1", "0");

        assertThat(sortie).contains("Erreur : Tâche #99 introuvable", "Au revoir !");
        verify(tacheService).lister();
    }

    @Test
    void uneSaisieInvalide_nArretePasLeMenu(CapturedOutput sortie) {
        saisir("5", "abc", "3", "Titre", "", "9", "3", "Titre", "", "", "demain", "42", "0");

        assertThat(sortie).contains("Nombre attendu : abc", "Choix hors de la liste : 9",
                "Date invalide : demain", "Choix inconnu : 42", "Au revoir !");
        verifyNoInteractions(tacheService);
    }

    @Test
    void creer_transmetLesSaisiesAuService() {
        when(tacheService.creer("Titre", null, Priorite.MOYENNE, null))
                .thenReturn(new Tache("Titre", Priorite.MOYENNE));

        saisir("3", "Titre", "", "", "", "0");

        verify(tacheService).creer("Titre", null, Priorite.MOYENNE, null);
    }

    @Test
    void rechercher_sansCritere_ignoreLesSaisiesVides() {
        saisir("11", "", "", "", "", "", "0");

        verify(rechercheTachesService).rechercher(null, null, null, "", "");
    }

    @Test
    void uneErreurDeBase_estAffichee_etLeMenuContinue(CapturedOutput sortie) {
        when(rechercheTachesService.rechercher(null, null, null, "", ""))
                .thenThrow(new InvalidDataAccessResourceUsageException("lower(bytea) n'existe pas"));

        saisir("11", "", "", "", "", "", "1", "0");

        assertThat(sortie).contains("problème d'accès à la base : lower(bytea) n'existe pas", "Au revoir !");
        verify(tacheService).lister();
    }

    @Test
    void laFinDeLaSaisie_quitteProprement(CapturedOutput sortie) {
        saisir("3");

        assertThat(sortie).contains("Au revoir !");
    }

    private void saisir(String... lignes) {
        menu.executer(new Scanner(String.join("\n", lignes) + "\n"));
    }
}
