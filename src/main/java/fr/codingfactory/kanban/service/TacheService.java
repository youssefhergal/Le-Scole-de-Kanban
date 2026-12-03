package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    // US-11 : toutes les tâches, triées selon le tri choisi par l'appelant
    public List<Tache> lister(Sort tri) {
        return taches.findAll(tri);
    }

    // US-11 : une page de tâches (numéro, taille et tri choisis par l'appelant)
    public Page<Tache> listerParPage(Pageable page) {
        return taches.findAll(page);
    }
}