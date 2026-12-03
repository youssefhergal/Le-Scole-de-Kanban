package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.service.RechercheTachesService;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu console (US-7). Il lit les saisies, appelle les services et affiche les résultats :
 * aucune règle métier ici.
 */
@Component
public class MenuConsole {

    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final RechercheTachesService rechercheTachesService;

    public MenuConsole(TacheService tacheService, UtilisateurService utilisateurService,
                       RechercheTachesService rechercheTachesService) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.rechercheTachesService = rechercheTachesService;
    }

    /** Lancé après le scénario de démonstration ; quitter le menu arrête l'application. */
    @EventListener
    public void demarrer(ApplicationReadyEvent evenement) {
        executer(new Scanner(System.in));
        ConfigurableApplicationContext contexte = evenement.getApplicationContext();
        contexte.close();
    }

    /** Boucle du menu, jusqu'au choix « quitter » ou à la fin de la saisie. */
    void executer(Scanner saisie) {
        try {
            while (true) {
                afficherMenu();
                String choix = lire(saisie, "Votre choix");
                if (choix.equals("0")) {
                    break;
                }
                traiter(choix, saisie);
            }
        } catch (NoSuchElementException e) {
            System.out.println();
        }
        System.out.println("Au revoir !");
    }

    /** Une erreur est affichée proprement, puis le menu reprend. */
    private void traiter(String choix, Scanner saisie) {
        try {
            switch (choix) {
                case "1" -> lister();
                case "2" -> creer(saisie);
                case "3" -> faireAvancer(saisie);
                case "4" -> rechercher(saisie);
                default -> System.out.println("Choix inconnu : " + choix);
            }
        } catch (KanbanException | IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        } catch (DataIntegrityViolationException e) {
            System.out.println("Erreur : donnée refusée par la base (texte trop long ?)");
        }
    }

    private static void afficherMenu() {
        System.out.println();
        System.out.println("=== MENU KANBAN ===");
        System.out.println("1. Lister les tâches");
        System.out.println("2. Créer une tâche");
        System.out.println("3. Faire avancer une tâche");
        System.out.println("4. Rechercher des tâches");
        System.out.println("0. Quitter");
    }

    private void lister() {
        List<Tache> taches = tacheService.lister();
        for (Statut statut : Statut.values()) {
            System.out.println("--- " + statut.getLibelle() + " ---");
            afficher(taches.stream().filter(t -> t.getStatut() == statut).sorted().toList());
        }
    }

    private void creer(Scanner saisie) {
        String titre = lire(saisie, "Titre");
        String description = lire(saisie, "Description (facultative)");
        Priorite priorite = lireChoix(saisie, "Priorité", Priorite.values());
        if (priorite == null) {
            priorite = Priorite.MOYENNE;
        }
        LocalDate echeance = lireDate(saisie, "Échéance AAAA-MM-JJ (facultative)");
        Tache tache = tacheService.creer(titre, description.isEmpty() ? null : description, priorite, echeance);
        System.out.println("Tâche créée : " + DemoKanban.ligne(tache));
    }

    private void faireAvancer(Scanner saisie) {
        Long id = lireId(saisie, "Numéro de la tâche");
        if (id == null) {
            System.out.println("Aucun numéro saisi");
            return;
        }
        Tache tache = tacheService.faireAvancer(id);
        System.out.println("Tâche #" + id + " : " + tache.getStatut().getLibelle());
    }

    private void rechercher(Scanner saisie) {
        System.out.println("Laisser vide pour ignorer un critère.");
        Statut statut = lireChoix(saisie, "Statut", Statut.values());
        Priorite priorite = lireChoix(saisie, "Priorité", Priorite.values());
        utilisateurService.lister().forEach(u -> System.out.println("  " + u.getId() + ". " + u.getNom()));
        Long idAssigne = lireId(saisie, "Numéro de la personne assignée");
        String mot = lire(saisie, "Mot du titre");
        String etiquette = lire(saisie, "Étiquette");
        afficher(rechercheTachesService.rechercher(statut, priorite, idAssigne, mot, etiquette));
    }

    private static void afficher(List<Tache> taches) {
        if (taches.isEmpty()) {
            System.out.println("  aucune tâche");
        }
        taches.forEach(t -> System.out.println(DemoKanban.ligne(t)));
    }

    // ---------- Saisie ----------

    private static String lire(Scanner saisie, String question) {
        System.out.print(question + " : ");
        return saisie.nextLine().strip();
    }

    /** @return la valeur choisie par son numéro, ou null si la saisie est vide */
    private static <E extends Enum<E>> E lireChoix(Scanner saisie, String question, E[] valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            System.out.println("  " + (i + 1) + ". " + valeurs[i]);
        }
        Long numero = lireId(saisie, question);
        if (numero == null) {
            return null;
        }
        if (numero < 1 || numero > valeurs.length) {
            throw new IllegalArgumentException("Choix hors de la liste : " + numero);
        }
        return valeurs[numero.intValue() - 1];
    }

    /** @return le nombre saisi, ou null si la saisie est vide */
    private static Long lireId(Scanner saisie, String question) {
        String texte = lire(saisie, question);
        if (texte.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(texte);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nombre attendu : " + texte);
        }
    }

    private static LocalDate lireDate(Scanner saisie, String question) {
        String texte = lire(saisie, question);
        if (texte.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texte);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide : " + texte);
        }
    }
}
