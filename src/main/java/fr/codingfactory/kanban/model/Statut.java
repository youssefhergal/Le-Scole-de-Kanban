package fr.codingfactory.kanban.model;

/**
 * Colonne du tableau Kanban dans laquelle se trouve une tâche.
 */
public enum Statut {
    A_FAIRE("À faire"),
    EN_COURS("En cours"),
    EN_REVUE("En revue"),
    TERMINEE("Terminée");

    private final String libelle;

    Statut(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Colonne suivante du tableau. TERMINEE est la dernière : elle n'a pas de suivante. */
    public Statut suivant() {
        return switch (this) {
            case A_FAIRE -> EN_COURS;
            case EN_COURS -> EN_REVUE;
            case EN_REVUE -> TERMINEE;
            case TERMINEE -> throw new IllegalStateException("TERMINEE est le dernier statut");
        };
    }

    /** @return {@code true} pour TERMINEE, la dernière colonne du tableau */
    public boolean estDernier() {
        return this == TERMINEE;
    }
}
