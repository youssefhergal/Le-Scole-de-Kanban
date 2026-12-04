package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès en base aux utilisateurs (US-3). */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    /**
     * Indique si un utilisateur existe déjà avec cet email (recherche insensible à la casse).
     */
    boolean existsByEmailIgnoreCase(String email);
}