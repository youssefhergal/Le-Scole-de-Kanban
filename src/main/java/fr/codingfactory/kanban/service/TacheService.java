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

    /**
     * Enregistre une tâche déjà construite (utilisé pour le jeu de données de démonstration).
     *
     * @param tache la tâche à enregistrer
     * @return la tâche enregistrée, avec son identifiant
     */
    public Tache enregistrer(Tache tache) {
        return taches.save(tache);
    }

    /** @return toutes les tâches, avec leur personne, projet et étiquettes */
    @Transactional(readOnly = true)
    public List<Tache> lister() {
        return taches.findAll();
    }

    /**
     * @param id identifiant de la tâche
     * @return la tâche
     * @throws TacheIntrouvableException si aucune tâche n'a cet identifiant
     */
    @Transactional(readOnly = true)
    public Tache trouver(Long id) {
        return taches.findById(id)
                .orElseThrow(() -> new TacheIntrouvableException(id));
    }

    /**
     * US-11 : toutes les tâches, triées par la base.
     *
     * @param tri le tri choisi par l'appelant, par exemple {@code Sort.by("echeance")}
     * @return les tâches triées
     */
    @Transactional(readOnly = true)
    public List<Tache> lister(Sort tri) {
        return taches.findAll(tri);
    }

    /**
     * US-11 : une page de tâches.
     *
     * @param page numéro, taille et tri de la page
     * @return la page demandée, avec le nombre total de tâches et de pages
     */
    @Transactional(readOnly = true)
    public Page<Tache> listerParPage(Pageable page) {
        return taches.findAll(page);
    }

    // ---------- US-2 : gérer les tâches ----------

    /**
     * Crée une tâche dans la colonne A_FAIRE.
     *
     * @param titre       titre obligatoire
     * @param description description, facultative
     * @param priorite    priorité obligatoire
     * @param echeance    échéance, facultative
     * @return la tâche créée
     * @throws IllegalArgumentException si le titre est vide
     */
    public Tache creer(String titre, String description, Priorite priorite, LocalDate echeance) {
        return taches.save(new Tache(titre, description, priorite, echeance));
    }

    /**
     * Remplace le titre, la description, la priorité et l'échéance d'une tâche.
     *
     * @param id          identifiant de la tâche
     * @param titre       nouveau titre, obligatoire
     * @param description nouvelle description, ou {@code null}
     * @param priorite    nouvelle priorité, obligatoire
     * @param echeance    nouvelle échéance, ou {@code null}
     * @return la tâche modifiée
     * @throws TacheIntrouvableException si la tâche n'existe pas
     */
    public Tache modifier(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        Tache tache = trouver(id);
        tache.renommer(titre);
        tache.setDescription(description);
        tache.changerPriorite(priorite);
        tache.setEcheance(echeance);
        return tache;
    }

    /**
     * @param id        identifiant de la tâche
     * @param etiquette l'étiquette à ajouter, non vide
     * @return la tâche modifiée
     * @throws TacheIntrouvableException si la tâche n'existe pas
     */
    public Tache ajouterEtiquette(Long id, String etiquette) {
        Tache tache = trouver(id);
        tache.ajouterEtiquette(etiquette);
        return tache;
    }

    /**
     * Passe la tâche dans la colonne suivante (A_FAIRE -> EN_COURS -> EN_REVUE -> TERMINEE).
     *
     * @param id identifiant de la tâche
     * @return la tâche modifiée
     * @throws TacheIntrouvableException                                     si la tâche n'existe pas
     * @throws fr.codingfactory.kanban.exception.TransitionInvalideException si la tâche est déjà terminée
     * @throws fr.codingfactory.kanban.exception.LimiteEnCoursException      si la personne a atteint sa limite
     */
    public Tache faireAvancer(Long id) {
        Tache tache = trouver(id);
        if (!tache.getStatut().estDernier()) {
            verifierLimiteSiEntreEnCours(tache.getAssigne(), tache.getStatut(), tache.getStatut().suivant());
        }
        tache.faireAvancer();
        return tache;
    }

    /**
     * Déplace une tâche dans une autre colonne. Entrer dans EN_COURS vérifie la limite
     * de tâches en cours de la personne assignée (US-10) ; le changement est historisé (US-8).
     *
     * @param id            identifiant de la tâche
     * @param nouveauStatut la colonne d'arrivée
     * @return la tâche modifiée
     * @throws TacheIntrouvableException                                           si la tâche n'existe pas
     * @throws fr.codingfactory.kanban.exception.TransitionInvalideException       pour une transition interdite
     * @throws fr.codingfactory.kanban.exception.LimiteEnCoursException            si la personne a atteint sa limite
     */
    public Tache changerStatut(Long id, Statut nouveauStatut) {
        Tache tache = trouver(id);
        verifierLimiteSiEntreEnCours(tache.getAssigne(), tache.getStatut(), nouveauStatut);
        tache.changerStatut(nouveauStatut);
        return tache;
    }

    /**
     * Confie une tâche à une personne. Si la tâche est déjà EN_COURS, elle compte dans la limite
     * de sa nouvelle personne (US-10).
     *
     * @param tacheId       identifiant de la tâche
     * @param utilisateurId identifiant de la personne
     * @return la tâche modifiée
     * @throws TacheIntrouvableException                                         tâche inconnue
     * @throws fr.codingfactory.kanban.exception.UtilisateurIntrouvableException utilisateur inconnu
     * @throws fr.codingfactory.kanban.exception.LimiteEnCoursException          si la personne a atteint sa limite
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

    /**
     * Supprime la tâche, ses commentaires et son historique.
     *
     * @param id identifiant de la tâche
     * @throws TacheIntrouvableException si la tâche n'existe pas
     */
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
