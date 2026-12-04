package fr.codingfactory.kanban.exception;

/**
 * Levée quand aucun utilisateur ne correspond à l'identifiant demandé.
 */
public class UtilisateurIntrouvableException extends KanbanException {

    private final Long id;

    /** @param id identifiant de l'utilisateur introuvable */
    public UtilisateurIntrouvableException(Long id) {
        super("Utilisateur #" + id + " introuvable");
        this.id = id;
    }

    /** @return l'identifiant demandé */
    public Long getId() {
        return id;
    }
}
