package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Opérations sur les tâches. Chaque méthode est une transaction : les modifications
 * faites sur l'entité sont enregistrées en base à la fin de la méthode.
 */
@Service
@Transactional
public class TacheService {

    private final TacheRepository taches;
    private final UtilisateurService utilisateurService;
    private final LimiteEnCoursService limiteEnCoursService;

    public TacheService(TacheRepository taches, UtilisateurService utilisateurService,
                        LimiteEnCoursService limiteEnCoursService) {
        this.taches = taches;
        this.utilisateurService = utilisateurService;
        this.limiteEnCoursService = limiteEnCoursService;
    }

    public Tache enregistrer(Tache tache) {
        return taches.save(tache);
    }

    @Transactional(readOnly = true)
    public List<Tache> lister() {
        return taches.findAll();
    }

    @Transactional(readOnly = true)
    public Tache trouver(Long id) {
        return taches.findById(id)
                .orElseThrow(() -> new TacheIntrouvableException(id));
    }

    // US-11 : toutes les tâches, triées selon le tri choisi par l'appelant
    @Transactional(readOnly = true)
    public List<Tache> lister(Sort tri) {
        return taches.findAll(tri);
    }

    // US-11 : une page de tâches (numéro, taille et tri choisis par l'appelant)
    @Transactional(readOnly = true)
    public Page<Tache> listerParPage(Pageable page) {
        return taches.findAll(page);
    }

    // ---------- US-2 : gérer les tâches ----------

    public Tache creer(String titre, String description, Priorite priorite, LocalDate echeance) {
        return taches.save(new Tache(titre, description, priorite, echeance));
    }

    public Tache modifier(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        Tache tache = trouver(id);
        tache.renommer(titre);
        tache.setDescription(description);
        tache.changerPriorite(priorite);
        tache.setEcheance(echeance);
        return tache;
    }

    public Tache ajouterEtiquette(Long id, String etiquette) {
        Tache tache = trouver(id);
        tache.ajouterEtiquette(etiquette);
        return tache;
    }

    /** Passe la tâche dans la colonne suivante (A_FAIRE -> EN_COURS -> EN_REVUE -> TERMINEE). */
    public Tache faireAvancer(Long id) {
        Tache tache = trouver(id);
        if (!tache.getStatut().estDernier()) {
            verifierLimiteSiEntreEnCours(tache.getAssigne(), tache.getStatut(), tache.getStatut().suivant());
        }
        tache.faireAvancer();
        return tache;
    }

    public Tache changerStatut(Long id, Statut nouveauStatut) {
        Tache tache = trouver(id);
        verifierLimiteSiEntreEnCours(tache.getAssigne(), tache.getStatut(), nouveauStatut);
        tache.changerStatut(nouveauStatut);
        return tache;
    }

    /**
     * @throws TacheIntrouvableException                                         tâche inconnue
     * @throws fr.codingfactory.kanban.exception.UtilisateurIntrouvableException utilisateur inconnu
     */
    public Tache assigner(Long tacheId, Long utilisateurId) {
        Tache tache = trouver(tacheId);
        Utilisateur utilisateur = utilisateurService.trouver(utilisateurId);
        if (!utilisateur.equals(tache.getAssigne())) {
            // une tâche déjà EN_COURS compte dans la limite de sa nouvelle personne
            verifierLimiteSiEntreEnCours(utilisateur, null, tache.getStatut());
        }
        tache.assigner(utilisateur);
        return tache;
    }

    public void supprimer(Long id) {
        taches.delete(trouver(id));
    }

    // ---------- US-6 : commenter une tâche ----------

    /**
     * Ajoute un commentaire à une tâche existante.
     * @throws TacheIntrouvableException si la tâche n'existe pas
     * @throws fr.codingfactory.kanban.exception.UtilisateurIntrouvableException si l'auteur n'existe pas
     */
    public Commentaire commenter(Long idTache, Long idAuteur, String texte) {
        Tache tache = trouver(idTache);
        Utilisateur auteur = utilisateurService.trouver(idAuteur);
        return tache.commenter(auteur, texte);
    }

    /**
     * Les commentaires d'une tâche, en ordre chronologique (copie pour éviter toute modification externe).
     * @throws TacheIntrouvableException si la tâche n'existe pas
     */
    @Transactional(readOnly = true)
    public List<Commentaire> listerCommentaires(Long idTache) {
        List<Commentaire> liste = trouver(idTache).getCommentaires();
        return new ArrayList<>(liste);
    }

    /**
     * US-10 : la limite ne se vérifie que lorsqu'une tâche ENTRE dans EN_COURS
     * (une tâche déjà EN_COURS n'est pas recomptée ; sans assigné, pas de limite).
     */
    private void verifierLimiteSiEntreEnCours(Utilisateur personne, Statut avant, Statut apres) {
        if (apres == Statut.EN_COURS && avant != Statut.EN_COURS) {
            limiteEnCoursService.verifier(personne);
        }
    }
}
