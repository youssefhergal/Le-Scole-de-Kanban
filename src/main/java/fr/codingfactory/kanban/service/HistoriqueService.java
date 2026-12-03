package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.repository.ChangementStatutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Historique des changements de statut des tâches (US-8).
 * L'historique est écrit par l'entité Tache elle-même (dans changerStatut) ; ce service ne fait que le lire.
 */
@Service
@Transactional(readOnly = true)
public class HistoriqueService {

    private final ChangementStatutRepository changements;
    private final TacheService tacheService;

    public HistoriqueService(ChangementStatutRepository changements, TacheService tacheService) {
        this.changements = changements;
        this.tacheService = tacheService;
    }

    /**
     * Les changements de statut de la tâche, du plus ancien au plus récent.
     *
     * @throws fr.codingfactory.kanban.exception.TacheIntrouvableException si la tâche n'existe pas
     */
    public List<ChangementStatut> historique(Long tacheId) {
        tacheService.trouver(tacheId);
        return changements.findByTacheIdOrderByDateChangementAscIdAsc(tacheId);
    }
}
