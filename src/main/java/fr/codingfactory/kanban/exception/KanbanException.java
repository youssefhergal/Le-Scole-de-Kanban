package fr.codingfactory.kanban.exception;

/**
 * Exception métier racine de l'application Kanban (non vérifiée).
 */
public class KanbanException extends RuntimeException {

    public KanbanException(String message) {
        super(message);
    }
}
