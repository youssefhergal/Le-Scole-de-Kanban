package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Projet regroupant une liste ordonnée de tâches.
 */
public class Projet implements Identifiable<Long> {

    private final Long id;
    private String nom;
    private final List<Tache> taches = new ArrayList<>();

    public Projet(Long id, String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du projet est obligatoire");
        }
        this.id = id;
        this.nom = nom;
    }

    /**
     * Ajoute une tâche à la fin du projet.
     *
     * @return false si la tâche était déjà dans le projet
     */
    public boolean ajouterTache(Tache tache) {
        Objects.requireNonNull(tache, "La tâche ne peut pas être null");
        if (taches.contains(tache)) {
            return false;
        }
        return taches.add(tache);
    }

    /**
     * Retire la tâche ayant cet identifiant.
     *
     * @return true si une tâche a été retirée
     */
    public boolean retirerTache(Long id) {
        return taches.removeIf(t -> Objects.equals(t.getId(), id));
    }

    /** Vue non modifiable de la liste interne. */
    public List<Tache> getTaches() {
        return Collections.unmodifiableList(taches);
    }

    @Override
    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Projet autre)) return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Projet #" + id + " " + nom + " (" + taches.size() + " tâches)";
    }
}
