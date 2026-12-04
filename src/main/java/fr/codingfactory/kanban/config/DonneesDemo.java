package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.service.ProjetService;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import static fr.codingfactory.kanban.config.Affichage.*;

/**
 * Jeu de données de démonstration, créé au démarrage si la base est vide (premier lancement).
 * Rien n'est affiché d'autre : le tableau et la démonstration sont accessibles depuis le menu.
 */
@Component
public class DonneesDemo implements CommandLineRunner {

    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final ProjetService projetService;

    public DonneesDemo(TacheService tacheService, UtilisateurService utilisateurService, ProjetService projetService) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.projetService = projetService;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        cadre("KANBAN BOARD");
        if (utilisateurService.compter() == 0) {
            info(gris("Premier lancement : création des données de démonstration"));
            creerDonnees();
        } else {
            info(gris("Données retrouvées dans la base"));
        }
    }

    private void creerDonnees() {
        Utilisateur alice = utilisateurService.creer("Alice", "alice@kanban.fr");
        Utilisateur bob = utilisateurService.creer("Bob", "bob@kanban.fr");
        Utilisateur chloe = utilisateurService.creer("Chloé", "chloe@kanban.fr");

        LocalDate auj = LocalDate.now();

        Projet site = projetService.creer("Site web");
        Projet outil = projetService.creer("Outil interne");

        // À FAIRE
        ranger(site, creer("Écrire la page de connexion", Priorite.HAUTE, auj.plusDays(2), bob, Statut.A_FAIRE, "front"));
        ranger(outil, creer("Corriger la fuite mémoire", Priorite.CRITIQUE, auj.plusDays(1), alice, Statut.A_FAIRE, "bug", "back"));
        creer("Mettre à jour la doc", Priorite.BASSE, auj.minusDays(3), null, Statut.A_FAIRE, "doc");
        ranger(site, creer("Ajouter un thème sombre", Priorite.MOYENNE, null, null, Statut.A_FAIRE, "front"));

        // EN COURS
        creer("Revue du module paiement", Priorite.CRITIQUE, auj.minusDays(1), chloe, Statut.EN_COURS, "back", "sécurité");
        ranger(outil, creer("Créer le repository", Priorite.HAUTE, auj.plusDays(4), alice, Statut.EN_COURS, "back"));
        ranger(outil, creer("Configurer la CI", Priorite.MOYENNE, auj.plusDays(6), chloe, Statut.EN_COURS, "devops"));

        // EN REVUE
        creer("Calculer les statistiques", Priorite.HAUTE, auj.minusDays(2), chloe, Statut.EN_REVUE, "back");
        ranger(site, creer("Traduire l'interface", Priorite.BASSE, auj.plusDays(10), bob, Statut.EN_REVUE, "front", "i18n"));

        // TERMINÉE
        creer("Initialiser le dépôt Git", Priorite.MOYENNE, auj.minusDays(5), alice, Statut.TERMINEE, "devops");
        ranger(outil, creer("Modéliser les tâches", Priorite.CRITIQUE, auj.minusDays(4), chloe, Statut.TERMINEE, "back"));
        creer("Rédiger le README", Priorite.BASSE, null, bob, Statut.TERMINEE, "doc");
    }

    /** Construit la tâche, l'amène au statut voulu par des transitions autorisées, puis l'enregistre. */
    private Tache creer(String titre, Priorite priorite, LocalDate echeance, Utilisateur assigne,
                        Statut statutFinal, String... etiquettes) {
        Tache tache = new Tache(titre, null, priorite, echeance);
        if (assigne != null) {
            tache.assigner(assigne);
        }
        for (String etiquette : etiquettes) {
            tache.ajouterEtiquette(etiquette);
        }
        if (statutFinal != Statut.A_FAIRE) {
            tache.changerStatut(Statut.EN_COURS);
            tache.changerStatut(statutFinal);
        }
        return tacheService.enregistrer(tache);
    }

    private void ranger(Projet projet, Tache tache) {
        projetService.ajouterTache(projet.getId(), tache.getId());
    }
}
