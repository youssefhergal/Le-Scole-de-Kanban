package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.ChangementStatut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Accès en base à l'historique des changements de statut (US-8).
 * Les lignes sont créées par la tâche elle-même (cascade) : ce repository ne sert qu'à les relire.
 */
public interface ChangementStatutRepository extends JpaRepository<ChangementStatut, Long> {

    /** Historique d'une tâche, du plus ancien au plus récent ; l'id départage deux changements à la même date. */
    List<ChangementStatut> findByTacheIdOrderByDateChangementAscIdAsc(Long tacheId);
}
