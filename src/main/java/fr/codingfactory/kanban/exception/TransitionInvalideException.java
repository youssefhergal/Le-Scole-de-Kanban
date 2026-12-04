package fr.codingfactory.kanban.exception;

import fr.codingfactory.kanban.model.Statut;

/**
 * Levée quand une tâche tente un changement de statut interdit :
 * TERMINEE vers A_FAIRE, A_FAIRE vers TERMINEE, ou faire avancer une tâche déjà terminée.
 */
public class TransitionInvalideException extends KanbanException {

    private final Statut depart;
    private final Statut arrivee;

    /**
     * @param depart  statut actuel de la tâche
     * @param arrivee statut refusé
     */
    public TransitionInvalideException(Statut depart, Statut arrivee) {
        super("Transition interdite : " + depart + " -> " + arrivee);
        this.depart = depart;
        this.arrivee = arrivee;
    }

    /** Pour une tâche déjà terminée qu'on essaie de faire avancer : il n'y a pas de statut d'arrivée. */
    public TransitionInvalideException(String message) {
        super(message);
        this.depart = Statut.TERMINEE;
        this.arrivee = null;
    }

    /** @return le statut de départ */
    public Statut getDepart() {
        return depart;
    }

    /** @return le statut refusé, ou {@code null} pour une tâche terminée qu'on fait avancer */
    public Statut getArrivee() {
        return arrivee;
    }
}
