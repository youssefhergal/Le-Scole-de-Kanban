package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RechercheTachesService {
    private final TacheRepository taches;

    public RechercheTachesService(TacheRepository taches) {
        this.taches = taches;
    }

    public List<Tache> rechercher(Statut statut, Priorite priorite, Long idAssigne,
                                  String motDuTitre,
                                  String etiquette) {
        return taches.rechercher(statut, priorite, idAssigne, nettoyer(motDuTitre), nettoyer(etiquette));
    }

    // US-11 : la même recherche, triée et découpée en pages
    public Page<Tache> rechercherParPage(Statut statut, Priorite priorite, Long idAssigne,
                                         String motDuTitre, String etiquette, Pageable page) {
        return taches.rechercherParPage(statut, priorite, idAssigne,
                nettoyer(motDuTitre), nettoyer(etiquette), page);
    }

    public List<Tache> parStatut(Statut statut) {
        return taches.findByStatut(statut);
    }

    public List<Tache> parPriorite(Priorite priorite){
        return taches.findByPriorite(priorite);
    }

    public List<Tache> parAssigne(Long idAssigne){
        return taches.findByAssigneId(idAssigne);
    }

    public List<Tache> parMotDuTitre(String mot){
        return taches.findByTitreContainingIgnoreCase(mot);
    }

    private static String nettoyer(String texte) {
        return (texte == null || texte.isBlank()) ? null : texte.strip();
    }
}
