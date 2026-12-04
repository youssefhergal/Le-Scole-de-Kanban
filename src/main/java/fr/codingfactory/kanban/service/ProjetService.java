package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.ProjetIntrouvableException;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.ProjetRepository;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Opérations sur les projets (US-5).
 */
@Service
@Transactional
public class ProjetService {

    private final ProjetRepository projets;
    private final TacheRepository taches;
    private final TacheService tacheService;

    public ProjetService(ProjetRepository projets, TacheRepository taches, TacheService tacheService) {
        this.projets = projets;
        this.taches = taches;
        this.tacheService = tacheService;
    }

    /**
     * @param nom nom du projet, obligatoire
     * @return le projet créé
     * @throws IllegalArgumentException si le nom est vide
     */
    public Projet creer(String nom) {
        return projets.save(new Projet(nom));
    }

    /** @return tous les projets */
    @Transactional(readOnly = true)
    public List<Projet> lister() {
        return projets.findAll();
    }

    /** @throws ProjetIntrouvableException si aucun projet n'a cet identifiant */
    @Transactional(readOnly = true)
    public Projet trouver(Long id) {
        return projets.findById(id)
                .orElseThrow(() -> new ProjetIntrouvableException(id));
    }

    /**
     * @throws ProjetIntrouvableException                                  projet inconnu
     * @throws fr.codingfactory.kanban.exception.TacheIntrouvableException tâche inconnue
     */
    public void ajouterTache(Long projetId, Long tacheId) {
        trouver(projetId).ajouterTache(tacheService.trouver(tacheId));
    }

    /** @throws ProjetIntrouvableException si le projet n'existe pas */
    @Transactional(readOnly = true)
    public List<Tache> listerTaches(Long projetId) {
        trouver(projetId);
        return taches.findByProjetIdOrderById(projetId);
    }

    /** Supprime le projet et, par cascade, toutes ses tâches. */
    public void supprimer(Long id) {
        projets.delete(trouver(id));
    }
}
