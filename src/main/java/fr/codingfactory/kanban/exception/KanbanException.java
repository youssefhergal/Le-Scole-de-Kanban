package fr.codingfactory.kanban.exception;

/**
 * Exception métier racine de l'application Kanban (non vérifiée).
 * Toutes les règles métier refusées lèvent une sous-classe de celle-ci : le menu console
 * l'attrape et affiche son message, puis continue.
 */
public class KanbanException extends RuntimeException {

    /** @param message explication du refus, affichée à l'utilisateur */
    public KanbanException(String message) {
        super(message);
    }
}
