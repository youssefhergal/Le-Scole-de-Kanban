package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Recherche de tâches (US-4) et recherche paginée (US-11).
 * <p>
 * Les critères vides ou faits seulement d'espaces sont ignorés, et peuvent se combiner.
 */
@Service
public class RechercheTachesService {
    private final TacheRepository taches;

    public RechercheTachesService(TacheRepository taches) {
        this.taches = taches;
    }

    /**
     * Recherche multicritère : chaque critère {@code null} ou vide est ignoré.
     *
     * @param statut     statut exact, ou {@code null}
     * @param priorite   priorité exacte, ou {@code null}
     * @param idAssigne  identifiant de la personne assignée, ou {@code null}
     * @param motDuTitre mot contenu dans le titre, sans tenir compte de la casse
     * @param etiquette  étiquette exacte, sans tenir compte de la casse
     * @return les tâches qui respectent tous les critères donnés, sans doublon
     */
    public List<Tache> rechercher(Statut statut, Priorite priorite, Long idAssigne,
                                  String motDuTitre,
                                  String etiquette) {
        return taches.rechercher(statut, priorite, idAssigne, nettoyer(motDuTitre), nettoyer(etiquette));
    }

    /**
     * La même recherche que {@link #rechercher}, triée et découpée en pages par la base.
     *
     * @param statut     statut exact, ou {@code null}
     * @param priorite   priorité exacte, ou {@code null}
     * @param idAssigne  identifiant de la personne assignée, ou {@code null}
     * @param motDuTitre mot contenu dans le titre, ou {@code null}
     * @param etiquette  étiquette exacte, ou {@code null}
     * @param page       numéro, taille et tri de la page
     * @return la page de résultats
     */
    public Page<Tache> rechercherParPage(Statut statut, Priorite priorite, Long idAssigne,
                                         String motDuTitre, String etiquette, Pageable page) {
        return taches.rechercherParPage(statut, priorite, idAssigne,
                nettoyer(motDuTitre), nettoyer(etiquette), page);
    }

    /**
     * @param statut le statut cherché
     * @return les tâches de ce statut
     */
    public List<Tache> parStatut(Statut statut) {
        return taches.findByStatut(statut);
    }

    /**
     * @param priorite la priorité cherchée
     * @return les tâches de cette priorité
     */
    public List<Tache> parPriorite(Priorite priorite){
        return taches.findByPriorite(priorite);
    }

    /**
     * @param idAssigne identifiant de la personne
     * @return les tâches assignées à cette personne
     */
    public List<Tache> parAssigne(Long idAssigne){
        return taches.findByAssigneId(idAssigne);
    }

    /**
     * @param mot texte cherché dans le titre, sans tenir compte de la casse
     * @return les tâches dont le titre contient ce texte
     */
    public List<Tache> parMotDuTitre(String mot){
        return taches.findByTitreContainingIgnoreCase(mot);
    }

    private static String nettoyer(String texte) {
        return (texte == null || texte.isBlank()) ? null : texte.strip();
    }
}
