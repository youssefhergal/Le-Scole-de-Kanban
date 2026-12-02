package fr.codingfactory.kanban.service;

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

    public Utilisateur creer(String nom, String email) {
        return utilisateurs.save(new Utilisateur(nom, email));
    }

    public long compter() {
        return utilisateurs.count();
    }
}