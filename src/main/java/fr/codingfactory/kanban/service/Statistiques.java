package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service de statistiques construit à partir d'une collection de tâches.
 * Cette implémentation se contente de conserver une vue immuable des tâches
 * fournies. Des méthodes de calcul pourront être ajoutées ultérieurement.
 */
public class Statistiques {
    private final Repository<Tache, Long> repository;

    public Statistiques(List<Tache> taches) {
        Objects.requireNonNull(taches, "La liste de tâches ne peut pas être null");
        InMemoryRepository<Tache, Long> repo = new InMemoryRepository<>();
        taches.stream()
                .map(t -> Objects.requireNonNull(t, "Une tâche de la liste est null"))
                .forEach(repo::save);
        this.repository = repo;
    }

    public Map<Statut, Long> nombreParStatut() {
        return Arrays.stream(Statut.values())
                .collect(Collectors.toMap(
                        statut -> statut,
                        statut -> (long) repository.findAll(t -> t.getStatut() == statut).size(),
                        (a, b) -> a,
                        () -> new EnumMap<>(Statut.class)
                ));
    }

    public List<Tache> enRetard() {
        return repository.findAll(Tache::estEnRetard).stream()
                .sorted(Comparator.comparing(Tache::getEcheance))
                .toList();
    }

    public Map<Utilisateur, Long> chargeParUtilisateur() {
        return repository.findAll(t -> t.getAssigne() != null && t.getStatut() != Statut.TERMINEE)
                .stream()
                .collect(Collectors.groupingBy(Tache::getAssigne, Collectors.counting()));
    }

    public List<Tache> plusPrioritaires(int n){
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Tache::getPriorite).reversed())
                .limit(n)
                .toList();
    }

    public double tauxAvancement(){
        long total = repository.count();
        if (total == 0) {
            return 0d;
        }
        long terminees = repository.findAll(t -> t.getStatut() == Statut.TERMINEE).size();
        return (terminees * 100.0) / total;
    }

    public Set<String> toutesLesEtiquettes() {
        return repository.findAll().stream()
                .map(Tache::getEtiquettes)
                .flatMap(Set::stream)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public Optional<Tache> prochaineEcheance() {
        return repository.findAll(t -> t.getStatut() != Statut.TERMINEE && t.getEcheance() != null && !t.estEnRetard())
                .stream()
                .min(Comparator.comparing(Tache::getEcheance));
    }

    public String resumeParUtilisateur() {
        Map<Utilisateur, Long> charges = chargeParUtilisateur();
        return charges.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().getNom()))
                .map(e -> e.getKey().getNom() + ": " + e.getValue())
                .collect(Collectors.joining(System.lineSeparator()));
    }

}
