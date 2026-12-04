package fr.codingfactory.kanban.exception;

/** Levée quand une personne a déjà atteint la limite de tâches EN_COURS (US-10). */
public class LimiteEnCoursException extends KanbanException {
    /**
     * @param nomUtilisateur la personne concernée
     * @param nombreTaches   son nombre actuel de tâches EN_COURS
     * @param limite         la limite configurée ({@code kanban.limite-en-cours})
     */
    public LimiteEnCoursException(String nomUtilisateur, long nombreTaches, long limite) {
        super(nomUtilisateur + " a déjà " + nombreTaches + " tâche(s) en cours (limite : " + limite + ")");
    }
}
