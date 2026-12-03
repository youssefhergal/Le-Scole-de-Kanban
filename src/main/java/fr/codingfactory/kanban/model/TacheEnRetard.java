package fr.codingfactory.kanban.model;

import java.time.LocalDate;

/**
 * Résumé d'une tâche en retard (projection JPQL).
 *
 * @param nomAssigne null si la tâche n'est assignée à personne
 */
public record TacheEnRetard(Long id, String titre, LocalDate echeance, String nomAssigne) {
}