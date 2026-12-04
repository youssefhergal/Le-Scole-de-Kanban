package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.exception.TransitionInvalideException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Tâche du tableau Kanban, enregistrée en base.
 * Mutable : son statut, sa priorité et son assignation évoluent.
 */
@Entity
public class Tache implements Comparable<Tache> {

    /** Priorité décroissante, puis échéance la plus proche (sans échéance en dernier), puis id. */
    private static final Comparator<Tache> ORDRE_NATUREL =
            Comparator.comparing(Tache::getPriorite, Comparator.comparingInt(Priorite::getPoids).reversed())
                    .thenComparing(Tache::getEcheance, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Tache::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titre;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priorite priorite;

    private LocalDate echeance;

    @ManyToOne
    private Utilisateur assigne;

    /** US-5 : projet de la tâche (facultatif) ; côté propriétaire de la relation. */
    @ManyToOne
    private Projet projet;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tache_etiquettes", joinColumns = @JoinColumn(name = "tache_id"))
    @Column(name = "etiquette")
    private Set<String> etiquettes = new LinkedHashSet<>();

    /**
     * US-8 : historique des changements de statut, alimenté par changerStatut.
     * Enregistré et supprimé avec la tâche (cascade) ; orphanRemoval convient car
     * une ligne d'historique n'appartient jamais à une autre tâche.
     */
    @OneToMany(mappedBy = "tache", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChangementStatut> historique = new ArrayList<>();

    // US-6 : commentaires de la tâche, chargés avec la tâche pour un listage direct
    @OneToMany(mappedBy = "tache", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("date ASC")
    private List<Commentaire> commentaires = new ArrayList<>();

    /** Utilisé par Hibernate pour recréer l'objet à partir d'une ligne de la base. */
    protected Tache() {
    }

    /**
     * Crée une tâche dans la colonne A_FAIRE, non assignée.
     *
     * @param titre       titre obligatoire (espaces de début et de fin retirés)
     * @param description description libre, facultative
     * @param priorite    priorité obligatoire
     * @param echeance    date limite, facultative
     * @throws IllegalArgumentException si le titre est vide
     * @throws NullPointerException     si la priorité manque
     */
    public Tache(String titre, String description, Priorite priorite, LocalDate echeance) {
        this.titre = validerTitre(titre);
        this.description = description;
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire");
        this.echeance = echeance;
        this.statut = Statut.A_FAIRE;
    }

    // ---------- US-6 : commentaires ----------

    /**
     * Ajoute un commentaire à cette tâche.
     */
    public Commentaire commenter(Utilisateur auteur, String texte) {
        Objects.requireNonNull(auteur, "L'auteur du commentaire est obligatoire");
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le texte du commentaire ne peut pas être vide");
        }
        Commentaire c = new Commentaire(this, auteur, null, texte.strip());
        commentaires.add(c);
        return c;
    }

    /**
     * Crée une tâche sans description ni échéance.
     *
     * @param titre    titre obligatoire
     * @param priorite priorité obligatoire
     */
    public Tache(String titre, Priorite priorite) {
        this(titre, null, priorite, null);
    }

    // ---------- Méthodes métier ----------

    /**
     * Confie la tâche à une personne. La limite de tâches en cours est vérifiée par
     * {@link fr.codingfactory.kanban.service.TacheService#assigner}, pas ici.
     *
     * @param utilisateur la personne, ou {@code null} pour retirer l'assignation
     */
    public void assigner(Utilisateur utilisateur) {
        this.assigne = utilisateur;
    }

    /** US-5 : appelé uniquement par Projet.ajouterTache, qui met à jour les deux côtés de la relation. */
    void rattacher(Projet projet) {
        this.projet = projet;
    }

    /**
     * Change le statut de la tâche.
     *
     * @throws TransitionInvalideException pour TERMINEE -> A_FAIRE ou A_FAIRE -> TERMINEE
     */
    public void changerStatut(Statut nouveauStatut) {
        Objects.requireNonNull(nouveauStatut, "Le statut ne peut pas être null");
        if (nouveauStatut == statut) {
            return; // rien ne change : rien à historiser
        }
        if (statut == Statut.TERMINEE && nouveauStatut == Statut.A_FAIRE) {
            throw new TransitionInvalideException(statut, nouveauStatut);
        }
        if (statut == Statut.A_FAIRE && nouveauStatut == Statut.TERMINEE) {
            throw new TransitionInvalideException(statut, nouveauStatut);
        }
        historique.add(new ChangementStatut(this, statut, nouveauStatut)); // US-8
        this.statut = nouveauStatut;
    }

    /**
     * Fait passer la tâche dans la colonne suivante (A_FAIRE -> EN_COURS -> EN_REVUE -> TERMINEE).
     *
     * @throws TransitionInvalideException si la tâche est déjà terminée
     */
    public void faireAvancer() {
        if (statut.estDernier()) {
            throw new TransitionInvalideException("La tâche #" + id + " est déjà terminée : elle ne peut plus avancer");
        }
        changerStatut(statut.suivant());
    }

    /**
     * @param nouveauTitre nouveau titre, obligatoire
     * @throws IllegalArgumentException si le titre est vide
     */
    public void renommer(String nouveauTitre) {
        this.titre = validerTitre(nouveauTitre);
    }

    /**
     * Ajoute une étiquette (sans doublon).
     *
     * @param etiquette texte de l'étiquette, non vide
     * @throws IllegalArgumentException si l'étiquette est vide
     */
    public void ajouterEtiquette(String etiquette) {
        if (etiquette == null || etiquette.isBlank()) {
            throw new IllegalArgumentException("Une étiquette ne peut pas être vide");
        }
        etiquettes.add(etiquette.strip());
    }

    /** @return {@code true} si l'échéance est passée et que la tâche n'est pas terminée */
    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }

    /**
     * @param nouvellePriorite nouvelle priorité, obligatoire
     * @throws NullPointerException si la priorité manque
     */
    public void changerPriorite(Priorite nouvellePriorite) {
        this.priorite = Objects.requireNonNull(nouvellePriorite, "La priorité ne peut pas être null");
    }

    /** @param description nouvelle description, ou {@code null} pour l'effacer */
    public void setDescription(String description) {
        this.description = description;
    }

    /** @param echeance nouvelle échéance, ou {@code null} pour la retirer */
    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    private static String validerTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre d'une tâche est obligatoire");
        }
        return titre.strip();
    }

    // ---------- Getters ----------

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public Statut getStatut() {
        return statut;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public Utilisateur getAssigne() {
        return assigne;
    }

    public Projet getProjet() {
        return projet;
    }

    /** Vue non modifiable des étiquettes. */
    public Set<String> getEtiquettes() {
        return Collections.unmodifiableSet(etiquettes);
    }

    /** Vue non modifiable des commentaires, en ordre chronologique (plus anciens d'abord). */
    public List<Commentaire> getCommentaires() {
        return Collections.unmodifiableList(commentaires);
    }

    // ---------- equals / hashCode / compareTo / toString ----------

    /** Deux tâches sont égales si elles ont le même identifiant (non null). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tache autre)) return false;
        return id != null && id.equals(autre.id);
    }

    /** Constant : l'id passe de null à une valeur lors du premier save. */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    /**
     * Ordre naturel : priorité décroissante, puis échéance la plus proche
     * (les tâches sans échéance en dernier), puis identifiant.
     */
    @Override
    public int compareTo(Tache autre) {
        return ORDRE_NATUREL.compare(this, autre);
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priorite + "] " + titre + " (" + statut + ")";
    }
}