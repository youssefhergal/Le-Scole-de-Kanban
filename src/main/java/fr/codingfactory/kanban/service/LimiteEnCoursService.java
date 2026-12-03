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

    public LimiteEnCoursService(TacheRepository taches, @Value("${kanban.limite-en-cours}") long limite) {
        this.taches = taches;
        this.limite = limite;
    }

    public void verifier(Utilisateur utilisateur) {
        if (utilisateur == null) {         //condition a voir supprimer avec la regle metier a decider
            return;                       // tâche assignée à personne : aucune limite à vérifier.
        }
        long enCours = taches.countByAssigneIdAndStatut(utilisateur.getId(), Statut.EN_COURS);
        if (enCours >= limite) {
            throw new LimiteEnCoursException(utilisateur.getNom(), enCours, limite);
        }
    }

    public long getLimite() {
        return limite;
    }
}
