package fr.codingfactory.kanban;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;
import fr.codingfactory.kanban.service.Statistiques;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Démonstration du TP 1 : jeu de données, tableau Kanban, statistiques et exceptions.
 */
public class App {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM");

    public static void main(String[] args) {

        // ---------- 1. Les trois repositories (une seule classe générique) ----------
        Repository<Utilisateur, Long> utilisateurRepo = new InMemoryRepository<>();
        Repository<Tache, Long> tacheRepo = new InMemoryRepository<>();
        Repository<Projet, Long> projetRepo = new InMemoryRepository<>();

        // ---------- 2. Jeu de données ----------
        Utilisateur alice = utilisateurRepo.save(new Utilisateur(1L, "Alice", "alice@kanban.fr"));
        Utilisateur bob = utilisateurRepo.save(new Utilisateur(2L, "Bob", "bob@kanban.fr"));
        Utilisateur chloe = utilisateurRepo.save(new Utilisateur(3L, "Chloé", "chloe@kanban.fr"));

        Projet projet = projetRepo.save(new Projet(1L, "KanbanBoard"));

        // Dates relatives à aujourd'hui : les tâches "en retard" le restent quel que soit le jour d'exécution
        LocalDate auj = LocalDate.now();

        // À FAIRE
        creer(tacheRepo, projet, 1L, "Écrire la page de connexion", Priorite.HAUTE, auj.plusDays(2), bob, Statut.A_FAIRE, "front");
        creer(tacheRepo, projet, 2L, "Corriger la fuite mémoire", Priorite.CRITIQUE, auj.plusDays(1), alice, Statut.A_FAIRE, "bug", "back");
        creer(tacheRepo, projet, 3L, "Mettre à jour la doc", Priorite.BASSE, auj.minusDays(3), null, Statut.A_FAIRE, "doc");
        creer(tacheRepo, projet, 4L, "Ajouter un thème sombre", Priorite.MOYENNE, null, null, Statut.A_FAIRE, "front");

        // EN COURS
        creer(tacheRepo, projet, 5L, "Revue du module paiement", Priorite.CRITIQUE, auj.minusDays(1), chloe, Statut.EN_COURS, "back", "sécurité");
        creer(tacheRepo, projet, 6L, "Créer le repository", Priorite.HAUTE, auj.plusDays(4), alice, Statut.EN_COURS, "back");
        creer(tacheRepo, projet, 7L, "Configurer la CI", Priorite.MOYENNE, auj.plusDays(6), chloe, Statut.EN_COURS, "devops");

        // EN REVUE
        creer(tacheRepo, projet, 8L, "Calculer les statistiques", Priorite.HAUTE, auj.minusDays(2), chloe, Statut.EN_REVUE, "back");
        creer(tacheRepo, projet, 9L, "Traduire l'interface", Priorite.BASSE, auj.plusDays(10), bob, Statut.EN_REVUE, "front", "i18n");

        // TERMINÉE
        creer(tacheRepo, projet, 10L, "Initialiser le dépôt Git", Priorite.MOYENNE, auj.minusDays(5), alice, Statut.TERMINEE, "devops");
        creer(tacheRepo, projet, 11L, "Modéliser les tâches", Priorite.CRITIQUE, auj.minusDays(4), chloe, Statut.TERMINEE, "back");
        creer(tacheRepo, projet, 12L, "Rédiger le README", Priorite.BASSE, null, bob, Statut.TERMINEE, "doc");

        System.out.println(projet);
        System.out.println();

        // ---------- 3. Le tableau, colonne par colonne ----------
        for (Statut statut : Statut.values()) {
            List<Tache> colonne = tacheRepo.findAll(t -> t.getStatut() == statut).stream()
                    .sorted() // ordre de compareTo
                    .toList();
            System.out.println("=== " + statut.getLibelle().toUpperCase() + " (" + colonne.size() + ") ===");
            colonne.forEach(t -> System.out.println(ligne(t)));
            System.out.println();
        }

        // ---------- 4. Les statistiques ----------
        Statistiques stats = new Statistiques(tacheRepo.findAll());

        System.out.println("=== STATISTIQUES ===");
        System.out.println("Par statut         : " + stats.nombreParStatut());
        System.out.println("Avancement         : " + String.format(Locale.FRANCE, "%.1f %%", stats.tauxAvancement()));
        System.out.println("En retard          : " + titres(stats.enRetard()));
        System.out.println("Charge             : " + charge(stats.chargeParUtilisateur()));
        System.out.println("3 plus prioritaires: " + titres(stats.plusPrioritaires(3)));
        System.out.println("Étiquettes         : " + stats.toutesLesEtiquettes());
        System.out.println("Prochaine échéance : " + stats.prochaineEcheance()
                .map(t -> "#" + t.getId() + " " + t.getTitre() + " (" + t.getEcheance().format(FORMAT_DATE) + ")")
                .orElse("aucune"));
        System.out.println("Résumé par personne :");
        System.out.println(stats.resumeParUtilisateur());
        System.out.println();

        // ---------- 5. Recherche d'une tâche inexistante ----------
        System.out.println("=== ERREURS ===");
        try {
            Tache introuvable = tacheRepo.findById(99L)
                    .orElseThrow(() -> new TacheIntrouvableException(99L));
            System.out.println("Trouvée : " + introuvable); // jamais atteint
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        // ---------- 6. Transition interdite ----------
        try {
            Tache terminee = tacheRepo.findById(10L)
                    .orElseThrow(() -> new TacheIntrouvableException(10L));
            terminee.changerStatut(Statut.A_FAIRE); // TERMINEE -> A_FAIRE : interdit
        } catch (TransitionInvalideException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            Tache aFaire = tacheRepo.findById(4L)
                    .orElseThrow(() -> new TacheIntrouvableException(4L));
            aFaire.changerStatut(Statut.TERMINEE); // A_FAIRE -> TERMINEE : interdit
        } catch (KanbanException e) { // la classe mère attrape toutes les exceptions métier
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // ---------- Méthodes utilitaires ----------

    /**
     * Crée une tâche, l'amène au statut voulu en passant par des transitions autorisées,
     * puis l'enregistre dans le repository et dans le projet.
     */
    private static void creer(Repository<Tache, Long> repo, Projet projet, Long id, String titre,
                              Priorite priorite, LocalDate echeance, Utilisateur assigne,
                              Statut statutFinal, String... etiquettes) {
        Tache tache = new Tache(id, titre, null, priorite, echeance);
        if (assigne != null) {
            tache.assigner(assigne);
        }
        for (String etiquette : etiquettes) {
            tache.ajouterEtiquette(etiquette);
        }
        // A_FAIRE -> TERMINEE est interdit : on passe par EN_COURS
        if (statutFinal != Statut.A_FAIRE) {
            tache.changerStatut(Statut.EN_COURS);
            tache.changerStatut(statutFinal);
        }
        repo.save(tache);
        projet.ajouterTache(tache);
    }

    /** Une ligne du tableau : #2  [CRITIQUE] Corriger la fuite mémoire   échéance 02/12  Alice */
    private static String ligne(Tache t) {
        String echeance = t.getEcheance() == null ? "-----" : t.getEcheance().format(FORMAT_DATE);
        String assigne = t.getAssigne() == null ? "(non assignée)" : t.getAssigne().nom();
        String retard = t.estEnRetard() ? "  [EN RETARD]" : "";
        return String.format("#%-3d [%-8s] %-30s échéance %s  %s%s",
                t.getId(), t.getPriorite(), t.getTitre(), echeance, assigne, retard);
    }

    /** "#3 Mettre à jour la doc, #5 Revue du module paiement" */
    private static String titres(List<Tache> taches) {
        if (taches.isEmpty()) {
            return "aucune";
        }
        return taches.stream()
                .map(t -> "#" + t.getId() + " " + t.getTitre())
                .collect(Collectors.joining(", "));
    }

    /** {Alice=2, Bob=2, Chloé=3} au lieu du toString complet du record */
    private static String charge(Map<Utilisateur, Long> charge) {
        return charge.entrySet().stream()
                .sorted(Map.Entry.comparingByKey((a, b) -> a.nom().compareTo(b.nom())))
                .map(e -> e.getKey().nom() + "=" + e.getValue())
                .collect(Collectors.joining(", ", "{", "}"));
    }
}