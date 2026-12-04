package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.UtilisateurIntrouvableException;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

/**
 * Opérations sur les utilisateurs.
 */
@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurs;

    public UtilisateurService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    /**
     * Crée un utilisateur après avoir vérifié en base que son email n'est pas déjà utilisé.
     *
     * @param nom   nom, obligatoire
     * @param email email valide, unique (sans tenir compte de la casse)
     * @return l'utilisateur créé
     * @throws KanbanException          si l'email est déjà utilisé
     * @throws IllegalArgumentException si le nom est vide ou l'email invalide
     */
    public Utilisateur creer(String nom, String email) {
        // Vérification par requête que l'email n'est pas déjà utilisé (exigence métier)
        if (email != null && utilisateurs.existsByEmailIgnoreCase(email)) {
            throw new KanbanException("Un utilisateur avec l'email " + email + " existe déjà");
        }
        return utilisateurs.save(new Utilisateur(nom, email));
    }

    /**
     * @param id identifiant de l'utilisateur
     * @return l'utilisateur
     * @throws UtilisateurIntrouvableException si aucun utilisateur n'a cet identifiant
     */
    public Utilisateur trouver(Long id) {
        return utilisateurs.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException(id));
    }

    /** @return le nombre d'utilisateurs en base */
    public long compter() {
        return utilisateurs.count();
    }

    /** Retourne la liste de tous les utilisateurs enregistrés. */
    public java.util.List<Utilisateur> lister() {
        return utilisateurs.findAll();
    }
}