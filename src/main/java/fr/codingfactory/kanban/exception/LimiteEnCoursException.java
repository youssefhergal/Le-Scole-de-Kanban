package fr.codingfactory.kanban.exception;

public class LimiteEnCoursException extends KanbanException {
    /**
     * Levée quand une personne a déjà atteint la limite de tâches EN_COURS (US-10).
     */
    public LimiteEnCoursException(String nomUtilisateur, long nombreTaches, long limite) {
        super(nomUtilisateur + " a déjà " + nombreTaches + " tâche(s) en cours (limite : " + limite + ")");
    }
}
