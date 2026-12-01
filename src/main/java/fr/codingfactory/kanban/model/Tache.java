package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.repository.Identifiable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Tâche du tableau Kanban. Mutable : son statut, sa priorité et son assignation évoluent.
 */
public class Tache implements Identifiable<Long>, Comparable<Tache> {

    /** Priorité décroissante, puis échéance la plus proche (sans échéance en dernier), puis id. */
    private static final Comparator<Tache> ORDRE_NATUREL =
            Comparator.comparing(Tache::getPriorite, Comparator.comparingInt(Priorite::getPoids).reversed())
                    .thenComparing(Tache::getEcheance, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Tache::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private final Long id;
    private String titre;
    private String description;
    private Statut statut;
    private Priorite priorite;
    private LocalDate echeance;
    private Utilisateur assigne;
    private final Set<String> etiquettes = new LinkedHashSet<>();

    public Tache(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre d'une tâche est obligatoire");
        }
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire");
        this.echeance = echeance;
        this.statut = Statut.A_FAIRE;
    }

    public Tache(Long id, String titre, Priorite priorite) {
        this(id, titre, null, priorite, null);
    }

    // ---------- Méthodes métier ----------

    public void assigner(Utilisateur utilisateur) {
        this.assigne = utilisateur;
    }

    /**
     * Change le statut de la tâche.
     *
     * @throws TransitionInvalideException pour TERMINEE -> A_FAIRE ou A_FAIRE -> TERMINEE
     */
    public void changerStatut(Statut nouveauStatut) {
        Objects.requireNonNull(nouveauStatut, "Le statut ne peut pas être null");
        // TODO mardi : remplacer ces if par le pattern State
        if (statut == Statut.TERMINEE && nouveauStatut == Statut.A_FAIRE) {
            throw new TransitionInvalideException(statut, nouveauStatut);
        }
        if (statut == Statut.A_FAIRE && nouveauStatut == Statut.TERMINEE) {
            throw new TransitionInvalideException(statut, nouveauStatut);
        }
        this.statut = nouveauStatut;
    }

    public void ajouterEtiquette(String etiquette) {
        if (etiquette == null || etiquette.isBlank()) {
            throw new IllegalArgumentException("Une étiquette ne peut pas être vide");
        }
        etiquettes.add(etiquette.strip());
    }

    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }

    public void changerPriorite(Priorite nouvellePriorite) {
        this.priorite = Objects.requireNonNull(nouvellePriorite, "La priorité ne peut pas être null");
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    // ---------- Getters ----------

    @Override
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

    /** Vue non modifiable des étiquettes. */
    public Set<String> getEtiquettes() {
        return Collections.unmodifiableSet(etiquettes);
    }

    // ---------- equals / hashCode / compareTo / toString ----------

    /** Deux tâches sont égales si elles ont le même identifiant (non null). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tache autre)) return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public int compareTo(Tache autre) {
        return ORDRE_NATUREL.compare(this, autre);
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priorite + "] " + titre + " (" + statut + ")";
    }
}
