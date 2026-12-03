package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.ChargeUtilisateur;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.TacheEnRetard;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Statistiques calculées directement par la base, en JPQL.
 */
public interface StatistiquesRepository extends Repository<Tache, Long> {

    /** Nombre de tâches non terminées par personne, de la plus chargée à la moins chargée. */
    @Query("""
            SELECT new fr.codingfactory.kanban.model.ChargeUtilisateur(u.nom, COUNT(t))
            FROM Tache t
            JOIN t.assigne u
            WHERE t.statut <> fr.codingfactory.kanban.model.Statut.TERMINEE
            GROUP BY u.id, u.nom
            ORDER BY COUNT(t) DESC, u.nom
            """)
    List<ChargeUtilisateur> chargeParPersonne();

    /** Tâches dont l'échéance est passée et qui ne sont pas terminées, de la plus ancienne à la plus récente. */
    @Query("""
            SELECT new fr.codingfactory.kanban.model.TacheEnRetard(t.id, t.titre, t.echeance, u.nom)
            FROM Tache t
            LEFT JOIN t.assigne u
            WHERE t.echeance < CURRENT_DATE
              AND t.statut <> fr.codingfactory.kanban.model.Statut.TERMINEE
            ORDER BY t.echeance
            """)
    List<TacheEnRetard> tachesEnRetard();
}