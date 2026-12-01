package fr.codingfactory.kanban.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repository qui garde les entités en mémoire, dans l'ordre d'insertion.
 *
 * @param <T>  type des entités stockées
 * @param <ID> type de leur identifiant
 */
public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> stockage = new LinkedHashMap<>();

    @Override
    public T save(T entite) {
        Objects.requireNonNull(entite, "Impossible d'enregistrer une entité null");
        if (entite.getId() == null) {
            throw new IllegalArgumentException("Impossible d'enregistrer une entité sans identifiant : " + entite);
        }
        stockage.put(entite.getId(), entite);
        return entite;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(stockage.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(stockage.values());
    }

    @Override
    public List<T> findAll(Predicate<? super T> filtre) {
        return stockage.values().stream().filter(Objects.requireNonNull(filtre, "Le filtre ne peut pas être null")).toList();
    }

    @Override
    public boolean deleteById(ID id) {
        return stockage.remove(id) != null;
    }

    @Override
    public long count() {
        return stockage.size();
    }
}
