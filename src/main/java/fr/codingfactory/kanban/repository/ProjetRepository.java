package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès en base aux projets (US-5) : les opérations CRUD de {@link JpaRepository} suffisent. */
public interface ProjetRepository extends JpaRepository<Projet, Long> {
}
