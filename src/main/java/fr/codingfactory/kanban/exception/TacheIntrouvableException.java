package fr.codingfactory.kanban.exception;

/**
 * Levée quand aucune tâche ne correspond à l'identifiant demandé.
 */
public class TacheIntrouvableException extends KanbanException {

    private final Long id;

    /** @param id identifiant de la tâche introuvable */
    public TacheIntrouvableException(Long id) {
        super("Tâche #" + id + " introuvable");
        this.id = id;
    }

    /** @return l'identifiant demandé */
    public Long getId() {
        return id;
    }
}
