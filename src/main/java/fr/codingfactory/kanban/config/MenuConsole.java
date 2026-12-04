package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.service.HistoriqueService;
import fr.codingfactory.kanban.service.LimiteEnCoursService;
import fr.codingfactory.kanban.service.ProjetService;
import fr.codingfactory.kanban.service.RechercheTachesService;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;

import static fr.codingfactory.kanban.config.Affichage.*;

/**
 * Menu console (US-7). Il lit les saisies, appelle les services et affiche les résultats :
 * aucune règle métier ici. Toutes les user stories y sont accessibles, ainsi que la démonstration complète.
 */
@Component
public class MenuConsole {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final RechercheTachesService rechercheTachesService;
    private final ProjetService projetService;
    private final HistoriqueService historiqueService;
    private final LimiteEnCoursService limiteEnCoursService;
    private final DemoKanban demo;

    public MenuConsole(TacheService tacheService, UtilisateurService utilisateurService,
                       RechercheTachesService rechercheTachesService, ProjetService projetService,
                       HistoriqueService historiqueService, LimiteEnCoursService limiteEnCoursService,
                       DemoKanban demo) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.rechercheTachesService = rechercheTachesService;
        this.projetService = projetService;
        this.historiqueService = historiqueService;
        this.limiteEnCoursService = limiteEnCoursService;
        this.demo = demo;
    }

    /** Lancé une fois l'application prête ; quitter le menu arrête l'application. */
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
                System.out.println();
                traiter(choix, saisie);
            }
        } catch (NoSuchElementException e) {
            System.out.println();
        }
        System.out.println();
        info(gras("Au revoir !"));
    }

    /** Une erreur est affichée proprement, puis le menu reprend. */
    private void traiter(String choix, Scanner saisie) {
        try {
            switch (choix) {
                case "1" -> tableauKanban(tacheService.lister());
                case "2" -> detail(saisie);
                case "3" -> creer(saisie);
                case "4" -> modifier(saisie);
                case "5" -> faireAvancer(saisie);
                case "6" -> changerStatut(saisie);
                case "7" -> assigner(saisie);
                case "8" -> ajouterEtiquette(saisie);
                case "9" -> commenter(saisie);
                case "10" -> supprimer(saisie);
                case "11" -> rechercher(saisie);
                case "12" -> listerParPage(saisie);
                case "13" -> utilisateurs();
                case "14" -> creerUtilisateur(saisie);
                case "15" -> projets();
                case "16" -> creerProjet(saisie);
                case "17" -> rangerDansProjet(saisie);
                case "18" -> supprimerProjet(saisie);
                case "19" -> statistiques();
                case "20" -> demo.lancer();
                default -> erreur("Choix inconnu : " + choix);
            }
        } catch (KanbanException | IllegalArgumentException e) {
            erreur(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            erreur("donnée refusée par la base (texte trop long ?)");
        } catch (DataAccessException e) {
            // tout autre problème de base : on l'affiche et le menu continue, l'application ne s'arrête pas
            erreur("problème d'accès à la base : " + e.getMostSpecificCause().getMessage());
        }
    }

    private static void afficherMenu() {
        System.out.println();
        cadre("MENU KANBAN");
        List<String> gauche = List.of(
                groupe("TÂCHES"),
                option("1", "Afficher le tableau"),
                option("2", "Détail d'une tâche"),
                option("3", "Créer une tâche"),
                option("4", "Modifier une tâche"),
                option("5", "Faire avancer une tâche"),
                option("6", "Changer le statut"),
                option("7", "Assigner une tâche"),
                option("8", "Ajouter une étiquette"),
                option("9", "Commenter une tâche"),
                option("10", "Supprimer une tâche"));
        List<String> droite = List.of(
                groupe("RECHERCHE"),
                option("11", "Rechercher des tâches"),
                option("12", "Lister page par page"),
                groupe("ÉQUIPE ET PROJETS"),
                option("13", "Utilisateurs"),
                option("14", "Créer un utilisateur"),
                option("15", "Projets et leurs tâches"),
                option("16", "Créer un projet"),
                option("17", "Ranger une tâche"),
                option("18", "Supprimer un projet"),
                groupe("ANALYSE"),
                option("19", "Statistiques"),
                option("20", "Démonstration complète"));
        deuxColonnes(gauche, droite, 38);
        System.out.println();
        System.out.println(option("0", "Quitter"));
        System.out.println();
    }

    private static String groupe(String titre) {
        return "  " + cyan(gras(titre));
    }

    private static String option(String numero, String libelle) {
        return "  " + " ".repeat(3 - numero.length()) + gras(numero) + "  " + libelle;
    }

    // ---------- Tâches ----------

    /** Toutes les informations d'une tâche, ses commentaires (US-6) et son historique (US-8). */
    private void detail(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        Tache t = tacheService.trouver(id);

        System.out.println();
        sousTitre("#" + t.getId() + " " + t.getTitre());
        valeur("Description", t.getDescription() == null ? gris("-") : t.getDescription());
        valeur("Priorité", t.getPriorite().name());
        valeur("Statut", cyan(t.getStatut().getLibelle()));
        valeur("Échéance", t.getEcheance() == null ? gris("-")
                : t.getEcheance().format(FORMAT_DATE) + (t.estEnRetard() ? rouge("  en retard") : ""));
        valeur("Assignée à", t.getAssigne() == null ? gris("personne") : t.getAssigne().getNom());
        valeur("Projet", t.getProjet() == null ? gris("aucun") : t.getProjet().getNom());
        valeur("Étiquettes", t.getEtiquettes().isEmpty() ? gris("aucune") : String.join(", ", t.getEtiquettes()));

        System.out.println();
        sousTitre("Commentaires");
        List<Commentaire> commentaires = tacheService.listerCommentaires(id);
        if (commentaires.isEmpty()) {
            info("  " + gris("aucun commentaire"));
        }
        commentaires.forEach(c -> info("  " + gris(c.getDate().format(FORMAT_DATE_HEURE)) + "  "
                + gras(c.getAuteur().getNom()) + " : " + c.getTexte()));

        System.out.println();
        sousTitre("Historique des statuts");
        List<ChangementStatut> historique = historiqueService.historique(id);
        if (historique.isEmpty()) {
            info("  " + gris("aucun changement de statut"));
        }
        historique.forEach(c -> info("  " + gris(c.getDateChangement().format(FORMAT_DATE_HEURE)) + "  "
                + c.getAncienStatut().getLibelle() + " -> " + c.getNouveauStatut().getLibelle()));
    }

    private void creer(Scanner saisie) {
        String titre = lire(saisie, "Titre");
        String description = lire(saisie, "Description (facultative)");
        Priorite priorite = lireChoix(saisie, "Priorité (vide = MOYENNE)", Priorite.values());
        if (priorite == null) {
            priorite = Priorite.MOYENNE;
        }
        LocalDate echeance = lireDate(saisie, "Échéance jj/mm/aaaa (facultative)");
        Tache tache = tacheService.creer(titre, description.isEmpty() ? null : description, priorite, echeance);
        ok("Créée", resume(tache));
    }

    /** US-2 : chaque champ laissé vide garde sa valeur actuelle. */
    private void modifier(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        Tache t = tacheService.trouver(id);
        info(resume(t));
        info(gris("Laisser vide pour garder la valeur actuelle."));

        String titre = lire(saisie, "Titre");
        String description = lire(saisie, "Description");
        Priorite priorite = lireChoix(saisie, "Priorité", Priorite.values());
        String echeance = lire(saisie, "Échéance jj/mm/aaaa (\"-\" pour la retirer)");

        Tache modifiee = tacheService.modifier(id,
                titre.isEmpty() ? t.getTitre() : titre,
                description.isEmpty() ? t.getDescription() : description,
                priorite == null ? t.getPriorite() : priorite,
                echeance.isEmpty() ? t.getEcheance() : echeance.equals("-") ? null : date(echeance));
        ok("Modifiée", resume(modifiee));
    }

    private void faireAvancer(Scanner saisie) {
        Long id = lireId(saisie, "Numéro de la tâche");
        if (id == null) {
            erreur("Aucun numéro saisi");
            return;
        }
        ok("Avancée", resume(tacheService.faireAvancer(id)));
    }

    private void changerStatut(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        Statut statut = lireChoix(saisie, "Nouveau statut", Statut.values());
        if (statut == null) {
            erreur("Aucun statut choisi");
            return;
        }
        ok("Déplacée", resume(tacheService.changerStatut(id, statut)));
    }

    private void assigner(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        listerUtilisateurs();
        Long idUtilisateur = lireIdObligatoire(saisie, "Numéro de la personne");
        ok("Assignée", resume(tacheService.assigner(id, idUtilisateur)));
    }

    private void ajouterEtiquette(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        String etiquette = lire(saisie, "Étiquette");
        ok("Étiquetée", resume(tacheService.ajouterEtiquette(id, etiquette)));
    }

    private void commenter(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        listerUtilisateurs();
        Long idAuteur = lireIdObligatoire(saisie, "Numéro de l'auteur");
        String texte = lire(saisie, "Commentaire");
        Commentaire c = tacheService.commenter(id, idAuteur, texte);
        ok("Commentée", "#" + id + "  " + gras(c.getAuteur().getNom()) + " : " + c.getTexte());
    }

    private void supprimer(Scanner saisie) {
        Long id = lireIdObligatoire(saisie, "Numéro de la tâche");
        Tache t = tacheService.trouver(id);
        if (confirmer(saisie, "Supprimer #" + id + " " + t.getTitre() + " ?")) {
            tacheService.supprimer(id);
            ok("Supprimée", "#" + id + " " + t.getTitre());
        } else {
            info(gris("Suppression annulée"));
        }
    }

    // ---------- Recherche ----------

    private void rechercher(Scanner saisie) {
        info(gris("Laisser vide pour ignorer un critère."));
        Statut statut = lireChoix(saisie, "Statut", Statut.values());
        Priorite priorite = lireChoix(saisie, "Priorité", Priorite.values());
        listerUtilisateurs();
        Long idAssigne = lireId(saisie, "Numéro de la personne assignée");
        String mot = lire(saisie, "Mot du titre");
        String etiquette = lire(saisie, "Étiquette");
        List<Tache> trouvees = rechercheTachesService.rechercher(statut, priorite, idAssigne, mot, etiquette);
        System.out.println();
        sousTitre(trouvees.size() + " tâche(s) trouvée(s)");
        tableau(trouvees, true);
    }

    /** Les tris proposés pour la liste page par page (US-11), tous faits par la base. */
    private enum Tri {
        ECHEANCE("Échéance la plus proche", Sort.by(Sort.Order.asc("echeance").nullsLast(), Sort.Order.asc("id"))),
        TITRE("Titre (A -> Z)", Sort.by("titre")),
        STATUT("Statut", Sort.by("statut", "id")),
        RECENTES("Plus récentes d'abord", Sort.by(Sort.Direction.DESC, "id"));

        private final String libelle;
        private final Sort sort;

        Tri(String libelle, Sort sort) {
            this.libelle = libelle;
            this.sort = sort;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    /** US-11 : les tâches triées par la base, une page à la fois. */
    private void listerParPage(Scanner saisie) {
        Tri choisi = lireChoix(saisie, "Tri (vide = échéance)", Tri.values());
        Tri tri = choisi == null ? Tri.ECHEANCE : choisi;
        Long taille = lireId(saisie, "Tâches par page (vide = 5)");
        if (taille != null && (taille < 1 || taille > 50)) {
            throw new IllegalArgumentException("La taille de page doit être entre 1 et 50");
        }
        Pageable demande = PageRequest.of(0, taille == null ? 5 : taille.intValue(), tri.sort);
        while (true) {
            Page<Tache> page = tacheService.listerParPage(demande);
            System.out.println();
            sousTitre("Page " + (page.getNumber() + 1) + "/" + Math.max(1, page.getTotalPages())
                    + gris("  " + page.getTotalElements() + " tâches, tri : " + tri.libelle));
            tableau(page.getContent(), true);

            String action = lire(saisie, "[Entrée] suivante, [p] précédente, [q] retour au menu").toLowerCase();
            if (action.equals("q") || (!action.equals("p") && !page.hasNext())) {
                return;
            }
            if (action.equals("p")) {
                demande = page.hasPrevious() ? page.previousPageable() : demande;
            } else {
                demande = page.nextPageable();
            }
        }
    }

    // ---------- Équipe et projets ----------

    /** US-3 et US-10 : les utilisateurs et leur nombre de tâches en cours par rapport à la limite. */
    private void utilisateurs() {
        List<Tache> taches = tacheService.lister();
        long limite = limiteEnCoursService.getLimite();
        List<List<Cellule>> lignes = new ArrayList<>();
        for (Utilisateur u : utilisateurService.lister()) {
            long enCours = taches.stream()
                    .filter(t -> t.getStatut() == Statut.EN_COURS && u.equals(t.getAssigne())).count();
            long total = taches.stream().filter(t -> u.equals(t.getAssigne())).count();
            lignes.add(List.of(
                    Cellule.de(String.valueOf(u.getId())),
                    Cellule.de(u.getNom()),
                    Cellule.de(Objects.toString(u.getEmail(), "-")),
                    Cellule.de(String.valueOf(total)),
                    new Cellule(enCours + " / " + limite, enCours >= limite ? Affichage::rouge : Affichage::vert)));
        }
        sousTitre("Utilisateurs" + gris("  limite : " + limite + " tâche(s) en cours par personne"));
        grille(List.of("#", "Nom", "Email", "Tâches", "En cours"), List.of(4, 12, 24, 6, 8), lignes);
    }

    private void creerUtilisateur(Scanner saisie) {
        String nom = lire(saisie, "Nom");
        String email = lire(saisie, "Email");
        Utilisateur u = utilisateurService.creer(nom, email);
        ok("Créé", "#" + u.getId() + " " + u.getNom() + gris("  " + u.getEmail()));
    }

    /** US-5 : chaque projet et ses tâches. */
    private void projets() {
        List<Projet> projets = projetService.lister();
        if (projets.isEmpty()) {
            info(gris("aucun projet"));
        }
        for (Projet p : projets) {
            System.out.println();
            sousTitre("Projet #" + p.getId() + " " + p.getNom());
            tableau(projetService.listerTaches(p.getId()), true);
        }
    }

    private void creerProjet(Scanner saisie) {
        String nom = lire(saisie, "Nom du projet");
        Projet p = projetService.creer(nom);
        ok("Créé", "Projet #" + p.getId() + " " + p.getNom());
    }

    private void rangerDansProjet(Scanner saisie) {
        listerProjets();
        Long idProjet = lireIdObligatoire(saisie, "Numéro du projet");
        Long idTache = lireIdObligatoire(saisie, "Numéro de la tâche");
        projetService.ajouterTache(idProjet, idTache);
        ok("Rangée", "#" + idTache + " dans le projet " + projetService.trouver(idProjet).getNom());
    }

    private void supprimerProjet(Scanner saisie) {
        listerProjets();
        Long id = lireIdObligatoire(saisie, "Numéro du projet");
        Projet p = projetService.trouver(id);
        int nombre = projetService.listerTaches(id).size();
        if (confirmer(saisie, "Supprimer le projet " + p.getNom() + " et ses " + nombre + " tâche(s) ?")) {
            projetService.supprimer(id);
            ok("Supprimé", "Projet " + p.getNom() + " et ses " + nombre + " tâche(s)");
        } else {
            info(gris("Suppression annulée"));
        }
    }

    // ---------- Analyse ----------

    /** Statistiques en mémoire, calculées par la base (US-9) et limite de tâches en cours (US-10). */
    private void statistiques() {
        demo.statistiques();
        demo.demoUs9();
        demo.demoUs10();
    }

    // ---------- Listes d'aide à la saisie ----------

    private void listerUtilisateurs() {
        utilisateurService.lister().forEach(u -> info("  " + cyan(String.valueOf(u.getId())) + "  " + u.getNom()));
    }

    private void listerProjets() {
        projetService.lister().forEach(p -> info("  " + cyan(String.valueOf(p.getId())) + "  " + p.getNom()));
    }

    // ---------- Saisie ----------

    private static String lire(Scanner saisie, String question) {
        System.out.print("  " + cyan("» ") + question + " : ");
        return saisie.nextLine().strip();
    }

    private static boolean confirmer(Scanner saisie, String question) {
        return lire(saisie, question + " (o/N)").equalsIgnoreCase("o");
    }

    /** @return la valeur choisie par son numéro, ou null si la saisie est vide */
    private static <E extends Enum<E>> E lireChoix(Scanner saisie, String question, E[] valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            info("  " + cyan(String.valueOf(i + 1)) + "  " + valeurs[i]);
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

    private static Long lireIdObligatoire(Scanner saisie, String question) {
        Long id = lireId(saisie, question);
        if (id == null) {
            throw new IllegalArgumentException("Aucun numéro saisi");
        }
        return id;
    }

    private static LocalDate lireDate(Scanner saisie, String question) {
        String texte = lire(saisie, question);
        return texte.isEmpty() ? null : date(texte);
    }

    /** Accepte jj/mm/aaaa ou aaaa-mm-jj. */
    private static LocalDate date(String texte) {
        try {
            return texte.contains("/") ? LocalDate.parse(texte, FORMAT_DATE) : LocalDate.parse(texte);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide : " + texte);
        }
    }
}
