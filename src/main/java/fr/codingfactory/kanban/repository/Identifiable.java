package fr.codingfactory.kanban.repository;

/**
 * Tout objet stocké dans un repository possède un identifiant.
 *
 * @param <ID> type de l'identifiant
 */
public interface Identifiable<ID> {
    ID getId();
}
