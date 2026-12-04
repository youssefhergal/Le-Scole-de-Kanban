package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Statistiques calculées en mémoire, avec des streams, sur une liste de tâches.
 */
public class Statistiques {

    private final List<Tache> taches;

    /**
     * @param taches les tâches à analyser (copiées)
     * @throws NullPointerException si la liste ou une de ses tâches est {@code null}
     */
    public Statistiques(List<Tache> taches) {
        Objects.requireNonNull(taches, "La liste de tâches ne peut pas être null");
        taches.forEach(t -> Objects.requireNonNull(t, "Une tâche de la liste est null"));
        this.taches = List.copyOf(taches);
    }

    /** @return le nombre de tâches de chaque statut, tous les statuts présents (0 compris), dans l'ordre du tableau */
    public Map<Statut, Long> nombreParStatut() {
        return Arrays.stream(Statut.values())
                .collect(Collectors.toMap(
                        statut -> statut,
                        statut -> taches.stream().filter(t -> t.getStatut() == statut).count(),
                        (a, b) -> a,
                        () -> new EnumMap<>(Statut.class)
                ));
    }

    /** @return les tâches en retard, de l'échéance la plus ancienne à la plus récente */
    public List<Tache> enRetard() {
        return taches.stream()
                .filter(Tache::estEnRetard)
                .sorted(Comparator.comparing(Tache::getEcheance))
                .toList();
    }

    /** @return pour chaque personne, son nombre de tâches non terminées */
    public Map<Utilisateur, Long> chargeParUtilisateur() {
        return taches.stream()
                .filter(t -> t.getAssigne() != null && t.getStatut() != Statut.TERMINEE)
                .collect(Collectors.groupingBy(Tache::getAssigne, Collectors.counting()));
    }

    /**
     * @param n nombre de tâches voulues
     * @return les {@code n} tâches de plus haute priorité
     */
    public List<Tache> plusPrioritaires(int n) {
        return taches.stream()
                .sorted(Comparator.comparing(Tache::getPriorite).reversed())
                .limit(n)
                .toList();
    }

    /** @return le pourcentage de tâches terminées, de 0 à 100 (0 sans tâche) */
    public double tauxAvancement() {
        if (taches.isEmpty()) {
            return 0d;
        }
        long terminees = taches.stream().filter(t -> t.getStatut() == Statut.TERMINEE).count();
        return (terminees * 100.0) / taches.size();
    }

    /** @return toutes les étiquettes utilisées, sans doublon, par ordre alphabétique */
    public Set<String> toutesLesEtiquettes() {
        return taches.stream()
                .flatMap(t -> t.getEtiquettes().stream())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** @return la tâche non terminée et pas encore en retard dont l'échéance est la plus proche, si elle existe */
    public Optional<Tache> prochaineEcheance() {
        return taches.stream()
                .filter(t -> t.getStatut() != Statut.TERMINEE && t.getEcheance() != null && !t.estEnRetard())
                .min(Comparator.comparing(Tache::getEcheance));
    }

    /** @return une ligne « nom: nombre de tâches non terminées » par personne, par ordre alphabétique */
    public String resumeParUtilisateur() {
        return chargeParUtilisateur().entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getNom()))
                .map(e -> e.getKey().getNom() + ": " + e.getValue())
                .collect(Collectors.joining(System.lineSeparator()));
    }
}