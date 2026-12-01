package fr.codingfactory.kanban.exception;

import fr.codingfactory.kanban.model.Statut;

/**
 * Levée quand une tâche tente un changement de statut interdit.
 */
public class TransitionInvalideException extends KanbanException {

    private final Statut depart;
    private final Statut arrivee;

    public TransitionInvalideException(Statut depart, Statut arrivee) {
        super("Transition interdite : " + depart + " -> " + arrivee);
        this.depart = depart;
        this.arrivee = arrivee;
    }

    public Statut getDepart() {
        return depart;
    }

    public Statut getArrivee() {
        return arrivee;
    }
}
