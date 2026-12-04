package fr.codingfactory.kanban.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Commentaire d'une tâche (US-6).
 */
@Entity
public class Commentaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tache_id", nullable = false)
    private Tache tache;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false, length = 2000)
    private String texte;

    /** Utilisé par JPA */
    protected Commentaire() {
    }

    /**
     * @param tache  la tâche commentée, obligatoire
     * @param auteur l'auteur du commentaire, obligatoire
     * @param date   date du commentaire ; {@code null} pour maintenant
     * @param texte  le commentaire, non vide
     * @throws IllegalArgumentException si le texte est vide
     * @throws NullPointerException     si la tâche ou l'auteur manque
     */
    public Commentaire(Tache tache, Utilisateur auteur, LocalDateTime date, String texte) {
        this.tache = Objects.requireNonNull(tache, "La tâche est obligatoire");
        this.auteur = Objects.requireNonNull(auteur, "L'auteur est obligatoire");
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le texte du commentaire ne peut pas être vide");
        }
        this.texte = texte.strip();
        this.date = date != null ? date : LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Tache getTache() {
        return tache;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getTexte() {
        return texte;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Commentaire autre)) return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
