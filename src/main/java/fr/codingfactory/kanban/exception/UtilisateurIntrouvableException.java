package fr.codingfactory.kanban.exception;

/**
 * Levée quand aucun utilisateur ne correspond à l'identifiant demandé.
 */
public class UtilisateurIntrouvableException extends KanbanException {

    private final Long id;

    public UtilisateurIntrouvableException(Long id) {
        super("Utilisateur #" + id + " introuvable");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
