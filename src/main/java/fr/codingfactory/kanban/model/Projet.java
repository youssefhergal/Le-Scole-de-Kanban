package fr.codingfactory.kanban.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Projet regroupant des tâches (US-5), enregistré en base.
 */
@Entity
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    /**
     * Côté inverse de la relation : la clé étrangère projet_id est portée par Tache.
     * La cascade supprime les tâches avec leur projet.
     */
    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL)
    private List<Tache> taches = new ArrayList<>();

    /** Utilisé par Hibernate pour recréer l'objet à partir d'une ligne de la base. */
    protected Projet() {
    }

    /**
     * @param nom nom du projet, obligatoire (espaces de début et de fin retirés)
     * @throws IllegalArgumentException si le nom est vide
     */
    public Projet(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du projet est obligatoire");
        }
        this.nom = nom.strip();
    }

    /**
     * Range la tâche dans ce projet, en la retirant de son ancien projet s'il y en a un.
     * Les deux côtés de la relation sont mis à jour.
     */
    public void ajouterTache(Tache tache) {
        Objects.requireNonNull(tache, "La tâche ne peut pas être null");
        Projet ancien = tache.getProjet();
        if (this.equals(ancien)) {
            return;
        }
        if (ancien != null) {
            ancien.taches.remove(tache);
        }
        taches.add(tache);
        tache.rattacher(this);
    }

    /** Vue non modifiable des tâches du projet. */
    public List<Tache> getTaches() {
        return Collections.unmodifiableList(taches);
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    /** Deux projets sont égaux s'ils ont le même identifiant (non null). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Projet autre)) return false;
        return id != null && id.equals(autre.getId());
    }

    /** Constant : l'id passe de null à une valeur lors du premier save. */
    @Override
    public int hashCode() {
        return Projet.class.hashCode();
    }

    /** Sans les tâches : leur chargement est paresseux. */
    @Override
    public String toString() {
        return "Projet #" + id + " " + nom;
    }
}
