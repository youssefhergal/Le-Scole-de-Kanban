package fr.codingfactory.kanban.exception;

/**
 * Levée quand aucun projet ne correspond à l'identifiant demandé.
 */
public class ProjetIntrouvableException extends KanbanException {

    private final Long id;

    public ProjetIntrouvableException(Long id) {
        super("Projet #" + id + " introuvable");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
