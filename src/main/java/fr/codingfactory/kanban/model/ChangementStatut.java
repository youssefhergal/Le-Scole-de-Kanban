package fr.codingfactory.kanban.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/**
 * Ligne de l'historique d'une tâche : un changement de statut horodaté (US-8). Immuable.
 * Créé uniquement par {@link Tache#changerStatut(Statut)}, à chaque changement réussi.
 */
@Entity
public class ChangementStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tache_id")
    private Tache tache;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut nouveauStatut;

    @Column(nullable = false)
    private LocalDateTime dateChangement;

    /** Utilisé par Hibernate pour recréer l'objet à partir d'une ligne de la base. */
    protected ChangementStatut() {
    }

    ChangementStatut(Tache tache, Statut ancienStatut, Statut nouveauStatut) {
        this.tache = tache;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.dateChangement = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Tache getTache() {
        return tache;
    }

    public Statut getAncienStatut() {
        return ancienStatut;
    }

    public Statut getNouveauStatut() {
        return nouveauStatut;
    }

    public LocalDateTime getDateChangement() {
        return dateChangement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChangementStatut autre)) return false;
        return id != null && id.equals(autre.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return ancienStatut + " -> " + nouveauStatut + " (" + dateChangement + ")";
    }
}
