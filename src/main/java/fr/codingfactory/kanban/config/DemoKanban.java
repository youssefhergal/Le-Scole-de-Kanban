package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.LimiteEnCoursException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.service.Statistiques;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import fr.codingfactory.kanban.service.StatistiquesService;
import fr.codingfactory.kanban.service.RechercheTachesService;
import fr.codingfactory.kanban.service.LimiteEnCoursService;
import fr.codingfactory.kanban.service.HistoriqueService;
import fr.codingfactory.kanban.service.ProjetService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * Scénario de démonstration, exécuté automatiquement au démarrage de l'application.
 */
@Component
public class DemoKanban implements CommandLineRunner {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final StatistiquesService statistiquesService;
    private final RechercheTachesService rechercheTachesService;
    private final LimiteEnCoursService limiteEnCoursService;
    private final HistoriqueService historiqueService;
    private final ProjetService projetService;

    public DemoKanban(TacheService tacheService, UtilisateurService utilisateurService,
                      RechercheTachesService rechercheTachesService, LimiteEnCoursService limiteEnCoursService,
                      StatistiquesService statistiquesService, HistoriqueService historiqueService,
                      ProjetService projetService) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.rechercheTachesService = rechercheTachesService;
        this.limiteEnCoursService = limiteEnCoursService;
        this.statistiquesService = statistiquesService;
        this.historiqueService = historiqueService;
        this.projetService = projetService;
    }

    @Override
    public void run(String... args) {

        // ---------- 1. Données créées au PREMIER lancement seulement ----------
        if (utilisateurService.compter() == 0) {
            System.out.println(">>> Premier lancement : création des données de démonstration");
            creerDonnees();
        } else {
            System.out.println(">>> Données retrouvées dans la base : rien à créer");
        }
        System.out.println();

        // ---------- 2. Le tableau, colonne par colonne ----------
        List<Tache> taches = tacheService.lister();
        for (Statut statut : Statut.values()) {
            List<Tache> colonne = taches.stream()
                    .filter(t -> t.getStatut() == statut)
                    .sorted()
                    .toList();
            System.out.println("=== " + statut.getLibelle().toUpperCase() + " (" + colonne.size() + ") ===");
            colonne.forEach(t -> System.out.println(ligne(t)));
            System.out.println();
        }

        demoUs2();
        demoUs5();

        // ---------- 3. Les statistiques ----------
        Statistiques stats = new Statistiques(taches);
        System.out.println("=== STATISTIQUES ===");
        System.out.println("Par statut         : " + stats.nombreParStatut());
        System.out.println("Avancement         : " + String.format(Locale.FRANCE, "%.1f %%", stats.tauxAvancement()));
        System.out.println("En retard          : " + titres(stats.enRetard()));
        System.out.println("Charge             : " + charge(stats.chargeParUtilisateur()));
        System.out.println("3 plus prioritaires: " + titres(stats.plusPrioritaires(3)));
        System.out.println("Étiquettes         : " + stats.toutesLesEtiquettes());
        System.out.println();

        demoUs4();
        demoUs10();
        demoUs11();

        // ---------- 4. Les erreurs métier ----------
        System.out.println("=== ERREURS ===");
        try {
            tacheService.trouver(999L);
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        Tache terminee = taches.stream()
                .filter(t -> t.getStatut() == Statut.TERMINEE)
                .findFirst().orElseThrow();
        try {
            terminee.changerStatut(Statut.A_FAIRE);
        } catch (TransitionInvalideException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        Tache aFaire = taches.stream()
                .filter(t -> t.getStatut() == Statut.A_FAIRE)
                .findFirst().orElseThrow();
        try {
            aFaire.changerStatut(Statut.TERMINEE);
        } catch (KanbanException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
        demoUs9();
        demoUs8();
    }

    // ---------- US-9 : statistiques calculées par la base ----------

    private void demoUs9() {
        System.out.println();
        System.out.println("=== US-9 : STATISTIQUES CALCULÉES PAR LA BASE (JPQL) ===");

        System.out.println("Charge par personne :");
        statistiquesService.chargeParPersonne().forEach(c ->
                System.out.println("  " + c.nom() + " : " + c.nombreTaches() + " tâche(s) en cours"));

        System.out.println("Tâches en retard :");
        statistiquesService.tachesEnRetard().forEach(t ->
                System.out.println("  #" + t.id() + " " + t.titre()
                        + " (échéance " + t.echeance().format(FORMAT_DATE) + ", "
                        + (t.nomAssigne() == null ? "non assignée" : t.nomAssigne()) + ")"));
    }

    // ---------- US-8 : historique des changements de statut ----------

    /**
     * Affiche l'historique d'une tâche de chaque colonne : les changements ont été enregistrés
     * automatiquement par Tache.changerStatut lors de la création du jeu de données.
     */
    private void demoUs8() {
        System.out.println();
        System.out.println("=== US-8 : HISTORIQUE DES CHANGEMENTS DE STATUT ===");
        List<Tache> taches = tacheService.lister();
        for (Statut statut : Statut.values()) {
            taches.stream()
                    .filter(t -> t.getStatut() == statut)
                    .min(Comparator.comparing(Tache::getId))
                    .ifPresent(t -> {
                        System.out.println("#" + t.getId() + " " + t.getTitre() + " (" + t.getStatut() + ") :");
                        List<ChangementStatut> historique = historiqueService.historique(t.getId());
                        if (historique.isEmpty()) {
                            System.out.println("   (aucun changement de statut)");
                        }
                        historique.forEach(c -> System.out.println("   [" + c.getDateChangement().format(FORMAT_DATE_HEURE)
                                + "] " + c.getAncienStatut() + " -> " + c.getNouveauStatut()));
                    });
        }
        try {
            historiqueService.historique(999L);
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // ---------- Jeu de données ----------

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

    // ---------- Affichage ----------

    private static String ligne(Tache t) {
        String echeance = t.getEcheance() == null ? "-----" : t.getEcheance().format(FORMAT_DATE);
        String assigne = t.getAssigne() == null ? "(non assignée)" : t.getAssigne().getNom();
        String retard = t.estEnRetard() ? "  [EN RETARD]" : "";
        return String.format("#%-3d [%-8s] %-30s échéance %s  %s%s",
                t.getId(), t.getPriorite(), t.getTitre(), echeance, assigne, retard);
    }

    private static String titres(List<Tache> taches) {
        if (taches.isEmpty()) {
            return "aucune";
        }
        return taches.stream()
                .map(t -> "#" + t.getId() + " " + t.getTitre())
                .collect(Collectors.joining(", "));
    }

    private static String charge(Map<Utilisateur, Long> charge) {
        return charge.entrySet().stream()
                .sorted(Map.Entry.comparingByKey((a, b) -> a.getNom().compareTo(b.getNom())))
                .map(e -> e.getKey().getNom() + "=" + e.getValue())
                .collect(Collectors.joining(", ", "{", "}"));
    }

    // ---------- US-2 : gérer les tâches ----------

    /**
     * Crée une tâche, la modifie, l'assigne, la fait avancer puis la supprime, en passant par TacheService.
     * Après chaque opération, la tâche est relue en base pour montrer que la modification est enregistrée.
     * Termine par les refus métier : tâche ou utilisateur inconnu, transitions interdites.
     */
    private void demoUs2() {
        System.out.println("=== US-2 : GÉRER LES TÂCHES ===");
        Utilisateur personne = utilisateurService.lister().stream()
                .min(Comparator.comparing(Utilisateur::getId))
                .orElseThrow();

        Long id = tacheService.creer("Préparer la démo", "Brouillon", Priorite.BASSE, null).getId();
        afficherDepuisLaBase("Créée", id);

        tacheService.modifier(id, "Préparer la Sprint Review", "Scénario de 8 minutes",
                Priorite.HAUTE, LocalDate.now().plusDays(3));
        tacheService.ajouterEtiquette(id, "demo");
        afficherDepuisLaBase("Modifiée", id);

        tacheService.assigner(id, personne.getId());
        afficherDepuisLaBase("Assignée", id);
        essayer("Utilisateur inconnu", () -> tacheService.assigner(id, 999L));
        essayer("A_FAIRE -> TERMINEE", () -> tacheService.changerStatut(id, Statut.TERMINEE));

        tacheService.faireAvancer(id);
        afficherDepuisLaBase("Avancée", id);
        tacheService.faireAvancer(id);
        afficherDepuisLaBase("Avancée", id);
        tacheService.faireAvancer(id);
        afficherDepuisLaBase("Avancée", id);
        essayer("Avancer une tâche terminée", () -> tacheService.faireAvancer(id));
        essayer("TERMINEE -> A_FAIRE", () -> tacheService.changerStatut(id, Statut.A_FAIRE));

        tacheService.supprimer(id);
        essayer("Relire la tâche supprimée", () -> tacheService.trouver(id));
        System.out.println();
    }

    private void afficherDepuisLaBase(String operation, Long id) {
        Tache tache = tacheService.trouver(id);
        System.out.printf("%-10s : %s  %s  (%s)%n", operation, ligne(tache), tache.getEtiquettes(), tache.getStatut());
    }

    /** Exécute une opération qui doit être refusée, et affiche le message de l'exception métier. */
    private static void essayer(String cas, Runnable operation) {
        try {
            operation.run();
            System.out.printf("%-32s : aucune erreur (inattendu)%n", cas);
        } catch (KanbanException e) {
            System.out.printf("%-32s : %s%n", cas, e.getMessage());
        }
    }

    // ---------- US-5 : organiser les tâches en projets ----------

    /**
     * Liste les tâches de chaque projet, puis crée un projet temporaire avec deux tâches
     * et le supprime pour montrer que ses tâches disparaissent avec lui.
     */
    private void demoUs5() {
        System.out.println("=== US-5 : PROJETS ===");
        projetService.lister().forEach(p ->
                afficher(p.getNom(), projetService.listerTaches(p.getId())));

        Long idProjet = projetService.creer("Projet temporaire").getId();
        Long idPremiere = tacheService.creer("Tâche temporaire 1", null, Priorite.BASSE, null).getId();
        Long idSeconde = tacheService.creer("Tâche temporaire 2", null, Priorite.BASSE, null).getId();
        projetService.ajouterTache(idProjet, idPremiere);
        projetService.ajouterTache(idProjet, idSeconde);
        afficher("Avant suppression", projetService.listerTaches(idProjet));

        projetService.supprimer(idProjet);
        essayer("Relire le projet supprimé", () -> projetService.trouver(idProjet));
        essayer("Relire une tâche du projet", () -> tacheService.trouver(idPremiere));
        essayer("Projet inconnu", () -> projetService.listerTaches(999L));
        System.out.println();
    }

    // ---------- US-4 : recherches des taches ----------

    private void demoUs4() {
        System.out.println("=== RECHERCHE (US-4) ===");

        // requêtes dérivées
        afficher("Statut EN_COURS", rechercheTachesService.parStatut(Statut.EN_COURS));
        afficher("Priorité CRITIQUE", rechercheTachesService.parPriorite(Priorite.CRITIQUE));
        afficher("Titre contient \"PAGE\"", rechercheTachesService.parMotDuTitre("PAGE"));

        //id d'Alice retrouvé via ses tâches : à remplacer par utilisateurService (US-3) quand il sera disponible
        Long idAlice = tacheService.lister().stream()
                .map(Tache::getAssigne)
                .filter(u -> u != null && u.getNom().equals("Alice"))
                .map(Utilisateur::getId)
                .findFirst()
                .orElseThrow();
        afficher("Assignées à Alice", rechercheTachesService.parAssigne(idAlice));

        // @Query multicritère
        afficher("Étiquette \"BACK\"",
                rechercheTachesService.rechercher(null, null, null, null, "BACK"));
        afficher("EN_COURS + étiquette back",
                rechercheTachesService.rechercher(Statut.EN_COURS, null, null, null, "back"));
        afficher("CRITIQUE, mot \"   \" ignoré",
                rechercheTachesService.rechercher(null, Priorite.CRITIQUE, null, "   ", null));
        System.out.println();
    }

    private static void afficher(String critere, List<Tache> resultat) {
        System.out.println(critere + " -> " + titres(resultat));
    }

    // ---------- US-10 : limite de tâches en cours ----------

    private void demoUs10() {
        System.out.println("=== LIMITE DE TÂCHES EN COURS (US-10) : "
                + limiteEnCoursService.getLimite() + " par personne ===");

        tacheService.lister().stream()
                .map(Tache::getAssigne)
                .filter(Objects::nonNull)
                .distinct()
                .sorted(Comparator.comparing(Utilisateur::getNom))
                .forEach(u -> {
                    try {
                        limiteEnCoursService.verifier(u);
                        System.out.println(u.getNom() + " -> peut commencer une nouvelle tâche");
                    } catch (LimiteEnCoursException e) {
                        System.out.println(u.getNom() + " -> refus : " + e.getMessage());
                    }
                });
        System.out.println();
    }

    // ---------- US-11 : tri et pagination ----------

    private void demoUs11() {
        System.out.println("=== TRI ET PAGINATION (US-11) ===");

        // 1. tri par la base
        afficher("Toutes, triées par échéance",
                tacheService.lister(Sort.by("echeance")));

        // 2. une page de toutes les tâches
        afficherPage("Toutes, 5 par page, par titre",
                tacheService.listerParPage(PageRequest.of(0, 5, Sort.by("titre"))));

        // 3. la recherche paginée, en parcourant toutes les pages
        Pageable demande = PageRequest.of(0, 2, Sort.by("echeance"));
        Page<Tache> page;
        do {
            page = rechercheTachesService.rechercherParPage(null, null, null, null, "back", demande);
            afficherPage("Étiquette back, 2 par page", page);
            demande = page.nextPageable();
        } while (page.hasNext());
        System.out.println();
    }

    private static void afficherPage(String critere, Page<Tache> page) {
        System.out.println(critere + " : page " + (page.getNumber() + 1) + "/" + page.getTotalPages()
                + " (" + page.getTotalElements() + " tâches au total) -> " + titres(page.getContent()));
    }
}