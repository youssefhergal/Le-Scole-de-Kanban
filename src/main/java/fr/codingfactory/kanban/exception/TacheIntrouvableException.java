package fr.codingfactory.kanban.exception;

/**
 * Levée quand aucune tâche ne correspond à l'identifiant demandé.
 */
public class TacheIntrouvableException extends KanbanException {

    private final Long id;

    public TacheIntrouvableException(Long id) {
        super("Tâche #" + id + " introuvable");
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
