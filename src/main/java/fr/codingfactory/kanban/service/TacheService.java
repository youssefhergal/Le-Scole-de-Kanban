package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Opérations sur les tâches.
 */
@Service
public class TacheService {

    private final TacheRepository taches;

    public TacheService(TacheRepository taches) {
        this.taches = taches;
    }

    public Tache enregistrer(Tache tache) {
        return taches.save(tache);
    }

    public List<Tache> lister() {
        return taches.findAll();
    }

    public Tache trouver(Long id) {
        return taches.findById(id)
                .orElseThrow(() -> new TacheIntrouvableException(id));
    }
}