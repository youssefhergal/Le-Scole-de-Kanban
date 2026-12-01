package fr.codingfactory.kanban.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Accès aux données, indépendant du mode de stockage.
 *
 * @param <T>  type des entités stockées
 * @param <ID> type de leur identifiant
 */
public interface Repository<T extends Identifiable<ID>, ID> {

    /** Ajoute l'entité, ou remplace celle qui a le même identifiant. */
    T save(T entite);

    Optional<T> findById(ID id);

    List<T> findAll();

    List<T> findAll(Predicate<? super T> filtre);

    /** @return true si une entité a été supprimée */
    boolean deleteById(ID id);

    long count();
}
