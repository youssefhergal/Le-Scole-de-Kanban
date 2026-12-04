package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Mise en forme de la console, partagée par la démonstration et le menu : titres de section,
 * tableaux encadrés, messages de succès / refus / erreur, couleurs.
 * <p>
 * Les caractères de cadre utilisés existent aussi dans la page de codes 850 de la console Windows.
 * Les couleurs (codes ANSI) ne sont activées que dans un vrai terminal ; on peut les forcer ou les couper
 * avec {@code -Dkanban.couleurs=true|false}, ou les couper avec la variable d'environnement NO_COLOR.
 */
final class Affichage {

    static final int LARGEUR = 80;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM");

    private static final boolean COULEURS = Boolean.parseBoolean(System.getProperty("kanban.couleurs",
            String.valueOf(System.console() != null && System.getenv("NO_COLOR") == null)));

    private Affichage() {
    }

    // ---------- Couleurs ----------

    private static String ansi(String code, String texte) {
        return COULEURS ? "\u001B[" + code + "m" + texte + "\u001B[0m" : texte;
    }

    /**
     * @param texte le texte à colorer
     * @return le texte en gras (inchangé si les couleurs sont désactivées)
     */
    static String gras(String texte) {
        return ansi("1", texte);
    }

    /**
     * @param texte le texte à colorer
     * @return le texte en gris (inchangé si les couleurs sont désactivées)
     */
    static String gris(String texte) {
        return ansi("90", texte);
    }

    /**
     * @param texte le texte à colorer
     * @return le texte en rouge (inchangé si les couleurs sont désactivées)
     */
    static String rouge(String texte) {
        return ansi("31", texte);
    }

    /**
     * @param texte le texte à colorer
     * @return le texte en vert (inchangé si les couleurs sont désactivées)
     */
    static String vert(String texte) {
        return ansi("32", texte);
    }

    /**
     * @param texte le texte à colorer
     * @return le texte en jaune (inchangé si les couleurs sont désactivées)
     */
    static String jaune(String texte) {
        return ansi("33", texte);
    }

    /**
     * @param texte le texte à colorer
     * @return le texte en cyan (inchangé si les couleurs sont désactivées)
     */
    static String cyan(String texte) {
        return ansi("36", texte);
    }

    // ---------- Titres et cadres ----------

    /** Titre encadré, centré : utilisé pour l'en-tête de la démo et le menu. */
    static void cadre(String titre) {
        int interieur = 40;
        int gauche = (interieur - titre.length()) / 2;
        String centre = " ".repeat(gauche) + titre + " ".repeat(interieur - titre.length() - gauche);
        System.out.println(cyan("╔" + "═".repeat(interieur) + "╗"));
        System.out.println(cyan("║") + gras(centre) + cyan("║"));
        System.out.println(cyan("╚" + "═".repeat(interieur) + "╝"));
    }

    /** Début d'une partie de la démonstration. */
    static void section(String titre) {
        String debut = "══ " + titre.toUpperCase() + " ";
        System.out.println();
        System.out.println(cyan(gras(debut + "═".repeat(Math.max(3, LARGEUR - debut.length())))));
    }

    /** Titre secondaire, en gras, à l'intérieur d'une section. */
    static void sousTitre(String texte) {
        System.out.println("  " + gras(texte));
    }

    // ---------- Messages ----------

    /** Une ligne de texte, en retrait. */
    static void info(String texte) {
        System.out.println("  " + texte);
    }

    /**
     * Une opération réussie : {@code [ OK  ] opération  texte}.
     *
     * @param operation ce qui a été fait (« Créée », « Avancée »...)
     * @param texte     le résultat, en général le {@link #resume(Tache) résumé} de la tâche
     */
    static void ok(String operation, String texte) {
        System.out.println("  " + vert("[ OK  ]") + " " + completer(operation, 10) + " " + texte);
    }

    /** Un refus attendu (règle métier respectée). */
    static void refus(String cas, String message) {
        System.out.println("  " + jaune("[REFUS]") + " " + completer(cas, 28) + " " + gris(message));
    }

    /** Un message d'erreur en rouge : {@code Erreur : message}. */
    static void erreur(String message) {
        System.out.println("  " + rouge("Erreur : " + message));
    }

    /** « clé      valeur », les clés alignées. */
    static void valeur(String cle, String valeur) {
        System.out.println("  " + completer(cle, 20) + valeur);
    }

    /** « clé      a, b, c » renvoyé à la ligne si besoin, les lignes suivantes alignées sous la première valeur. */
    static void valeurs(String cle, List<String> elements) {
        envelopper("  " + completer(cle, 20), elements.isEmpty() ? List.of(gris("aucune")) : elements);
    }

    /** Un critère de recherche et les tâches trouvées (numéro et titre). */
    /**
     * Le résultat d'une recherche, avec le nombre de tâches trouvées.
     *
     * @param critere la recherche faite
     * @param taches  les tâches trouvées
     */
    static void resultat(String critere, List<Tache> taches) {
        resultat(critere, taches.size() + " tâche(s)", taches);
    }

    static void resultat(String critere, String detail, List<Tache> taches) {
        System.out.println("  " + gras(critere) + "  " + gris(detail));
        if (taches.isEmpty()) {
            System.out.println("      " + gris("aucune tâche"));
            return;
        }
        envelopper("      ", taches.stream().map(t -> "#" + t.getId() + " " + t.getTitre()).toList());
    }

    /** Barre de progression sur 20 caractères : 25 % en remplit 5. */
    static String barre(double pourcentage) {
        int taille = 20;
        int plein = (int) Math.round(pourcentage / 100 * taille);
        return vert("█".repeat(plein)) + gris("░".repeat(taille - plein));
    }

    /** Résumé d'une tâche sur une ligne : numéro, titre, priorité, statut, personne, étiquettes. */
    static String resume(Tache t) {
        String separateur = gris(" | ");
        String texte = gras("#" + t.getId() + " " + t.getTitre())
                + separateur + couleurPriorite(t.getPriorite()).apply(t.getPriorite().name())
                + separateur + cyan(t.getStatut().getLibelle())
                + separateur + (t.getAssigne() == null ? gris("non assignée") : t.getAssigne().getNom());
        if (!t.getEtiquettes().isEmpty()) {
            texte += separateur + gris(String.join(", ", t.getEtiquettes()));
        }
        return texte;
    }

    // ---------- Tableaux ----------

    /** Le tableau Kanban : un tableau par colonne (statut), les tâches triées par priorité. */
    static void tableauKanban(List<Tache> taches) {
        for (Statut statut : Statut.values()) {
            List<Tache> colonne = taches.stream().filter(t -> t.getStatut() == statut).sorted().toList();
            System.out.println();
            System.out.println("  " + cyan(gras(statut.getLibelle().toUpperCase())) + gris("  " + colonne.size() + " tâche(s)"));
            tableau(colonne, false);
        }
    }

    /** Tableau encadré des tâches ; la colonne Statut est utile quand les tâches sont mélangées. */
    static void tableau(List<Tache> taches, boolean avecStatut) {
        if (taches.isEmpty()) {
            System.out.println("    " + gris("aucune tâche"));
            return;
        }
        List<String> entetes = new ArrayList<>(List.of("#", "Priorité", "Titre"));
        List<Integer> largeurs = new ArrayList<>(List.of(4, 8, 30));
        if (avecStatut) {
            entetes.add("Statut");
            largeurs.add(8);
        }
        entetes.addAll(List.of("Échéance", "Assignée"));
        largeurs.addAll(List.of(8, 12));

        List<List<Cellule>> lignes = new ArrayList<>();
        for (Tache t : taches) {
            List<Cellule> cellules = new ArrayList<>();
            cellules.add(new Cellule(String.valueOf(t.getId()), UnaryOperator.identity()));
            cellules.add(new Cellule(t.getPriorite().name(), couleurPriorite(t.getPriorite())));
            cellules.add(new Cellule(t.getTitre(), UnaryOperator.identity()));
            if (avecStatut) {
                cellules.add(new Cellule(t.getStatut().getLibelle(), Affichage::cyan));
            }
            cellules.add(celluleEcheance(t));
            cellules.add(t.getAssigne() == null
                    ? new Cellule("-", Affichage::gris)
                    : new Cellule(t.getAssigne().getNom(), UnaryOperator.identity()));
            lignes.add(cellules);
        }
        grille(entetes, largeurs, lignes);
    }

    /** Tableau encadré quelconque : en-têtes, largeur de chaque colonne, puis les lignes. */
    static void grille(List<String> entetes, List<Integer> largeurs, List<List<Cellule>> lignes) {
        System.out.println(bordure("┌", "┬", "┐", largeurs));
        System.out.println(ligne(entetes.stream().map(e -> new Cellule(e, Affichage::gras)).toList(), largeurs));
        System.out.println(bordure("├", "┼", "┤", largeurs));
        lignes.forEach(cellules -> System.out.println(ligne(cellules, largeurs)));
        System.out.println(bordure("└", "┴", "┘", largeurs));
    }

    /** Texte d'une case et la couleur à lui appliquer une fois mis à la bonne largeur. */
    record Cellule(String texte, UnaryOperator<String> style) {

        /**
         * @param texte le texte de la case
         * @return une case sans couleur
         */
        static Cellule de(String texte) {
            return new Cellule(texte, UnaryOperator.identity());
        }
    }

    private static Cellule celluleEcheance(Tache t) {
        if (t.getEcheance() == null) {
            return new Cellule("-", Affichage::gris);
        }
        String date = t.getEcheance().format(FORMAT_DATE);
        return t.estEnRetard() ? new Cellule(date + " !", Affichage::rouge) : new Cellule(date, UnaryOperator.identity());
    }

    private static UnaryOperator<String> couleurPriorite(Priorite priorite) {
        return switch (priorite) {
            case CRITIQUE -> t -> rouge(gras(t));
            case HAUTE -> Affichage::jaune;
            case MOYENNE -> UnaryOperator.identity();
            case BASSE -> Affichage::gris;
        };
    }

    private static String bordure(String gauche, String milieu, String droite, List<Integer> largeurs) {
        StringBuilder sb = new StringBuilder("  " + gauche);
        for (int i = 0; i < largeurs.size(); i++) {
            sb.append("─".repeat(largeurs.get(i) + 2)).append(i < largeurs.size() - 1 ? milieu : droite);
        }
        return gris(sb.toString());
    }

    private static String ligne(List<Cellule> cellules, List<Integer> largeurs) {
        StringBuilder sb = new StringBuilder("  " + gris("│"));
        for (int i = 0; i < cellules.size(); i++) {
            Cellule c = cellules.get(i);
            // la largeur est calculée sur le texte seul : la couleur est ajoutée ensuite
            sb.append(' ').append(c.style().apply(completer(c.texte(), largeurs.get(i)))).append(' ').append(gris("│"));
        }
        return sb.toString();
    }

    /**
     * Affiche deux listes côte à côte (le menu) ; les lignes peuvent contenir des couleurs,
     * la largeur est calculée sur le texte visible.
     */
    static void deuxColonnes(List<String> gauche, List<String> droite, int largeurGauche) {
        for (int i = 0; i < Math.max(gauche.size(), droite.size()); i++) {
            String g = i < gauche.size() ? gauche.get(i) : "";
            String d = i < droite.size() ? droite.get(i) : "";
            System.out.println((g + " ".repeat(Math.max(1, largeurGauche - largeurVisible(g))) + d).stripTrailing());
        }
    }

    // ---------- Outils ----------

    /** Longueur du texte tel qu'il s'affiche, sans les codes de couleur. */
    static int largeurVisible(String texte) {
        return texte.replaceAll("\u001B\\[[0-9;]*m", "").length();
    }

    /** Le texte coupé ou complété par des espaces pour faire exactement {@code largeur} caractères. */
    static String completer(String texte, int largeur) {
        if (texte.length() > largeur) {
            return texte.substring(0, largeur - 3) + "...";
        }
        return texte + " ".repeat(largeur - texte.length());
    }

    /** Écrit les éléments séparés par des virgules, en revenant à la ligne avant {@link #LARGEUR}. */
    private static void envelopper(String prefixe, List<String> elements) {
        String retrait = " ".repeat(prefixe.length());
        StringBuilder ligne = new StringBuilder(prefixe);
        int longueur = prefixe.length();
        for (int i = 0; i < elements.size(); i++) {
            String element = elements.get(i) + (i < elements.size() - 1 ? ", " : "");
            if (longueur + element.length() > LARGEUR && longueur > retrait.length()) {
                System.out.println(ligne.toString().stripTrailing());
                ligne = new StringBuilder(retrait);
                longueur = retrait.length();
            }
            ligne.append(element);
            longueur += element.length();
        }
        System.out.println(ligne);
    }
}
