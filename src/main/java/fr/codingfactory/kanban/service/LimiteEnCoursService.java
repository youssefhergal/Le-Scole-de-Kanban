package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.LimiteEnCoursException;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Limite le nombre de tâches EN_COURS par personne (US-10).
 */
@Service
public class LimiteEnCoursService {
    private final TacheRepository taches;
    private final long limite;

    /**
     * @param taches accès aux tâches, pour compter celles EN_COURS
     * @param limite nombre maximum de tâches EN_COURS par personne ({@code kanban.limite-en-cours})
     */
    public LimiteEnCoursService(TacheRepository taches, @Value("${kanban.limite-en-cours}") long limite) {
        this.taches = taches;
        this.limite = limite;
    }

    /**
     * Vérifie qu'une personne peut commencer une tâche de plus. Le comptage est fait par la base.
     *
     * @param utilisateur la personne ; {@code null} (tâche non assignée) n'est jamais limité
     * @throws LimiteEnCoursException si la personne a déjà atteint la limite
     */
    public void verifier(Utilisateur utilisateur) {
        if (utilisateur == null) {         //condition a voir supprimer avec la regle metier a decider
            return;                       // tâche assignée à personne : aucune limite à vérifier.
        }
        long enCours = taches.countByAssigneIdAndStatut(utilisateur.getId(), Statut.EN_COURS);
        if (enCours >= limite) {
            throw new LimiteEnCoursException(utilisateur.getNom(), enCours, limite);
        }
    }

    /** @return la limite configurée */
    public long getLimite() {
        return limite;
    }
}
