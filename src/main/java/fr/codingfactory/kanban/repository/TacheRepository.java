package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Accès en base aux tâches : recherches (US-4), comptage pour la limite en cours (US-10),
 * tri et pagination (US-11), tâches d'un projet (US-5).
 * <p>
 * Les recherches simples et {@code findAll} chargent la personne, le projet et les étiquettes
 * dans la même requête ({@code @EntityGraph}) pour éviter le problème N+1.
 */
public interface TacheRepository extends JpaRepository<Tache, Long> {

    // ---------- Bonus N+1 : la personne, le projet et les étiquettes chargés avec les tâches, en une requête ----------

    @Override
    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findAll();

    /** Utilisé par US-11 pour trier toutes les tâches. */
    @Override
    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findAll(Sort sort);

    // ---------- US-4 : recherches simples ----------

    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findByStatut(Statut statut);

    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findByPriorite(Priorite priorite);

    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findByAssigneId(Long idAssigne);

    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findByTitreContainingIgnoreCase(String mot);

    // ---------- US-4 : recherche multicritère ----------
    // Les paramètres texte sont convertis (cast ... as String) : sinon PostgreSQL reçoit un null sans type,
    // le prend pour du binaire (bytea) et refuse lower(bytea). H2 n'a pas ce problème.

    @Query("""
            select distinct t from Tache t
            left join t.assigne a
            left join t.etiquettes e
            where (:statut is null or t.statut = :statut)
              and (:priorite is null or t.priorite = :priorite)
              and (:idAssigne is null or a.id = :idAssigne)
              and (cast(:mot as String) is null or lower(t.titre) like lower(concat('%', cast(:mot as String), '%')))
              and (cast(:etiquette as String) is null or lower(e) = lower(cast(:etiquette as String)))
            """)
    List<Tache> rechercher(@Param("statut") Statut statut,
                           @Param("priorite") Priorite priorite,
                           @Param("idAssigne") Long idAssigne,
                           @Param("mot") String mot,
                           @Param("etiquette") String etiquette);

    // US-5 : les tâches d'un projet
    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
    List<Tache> findByProjetIdOrderById(Long projetId);

    // US-10 : nombre de tâches d'une personne dans un statut donné
    long countByAssigneIdAndStatut(Long idAssigne, Statut statut);

    // US-11 : la même recherche, triée et découpée en pages
    @Query(value = """
            select distinct t from Tache t
            left join t.assigne a
            left join t.etiquettes e
            where (:statut is null or t.statut = :statut)
              and (:priorite is null or t.priorite = :priorite)
              and (:idAssigne is null or a.id = :idAssigne)
              and (cast(:mot as String) is null or lower(t.titre) like lower(concat('%', cast(:mot as String), '%')))
              and (cast(:etiquette as String) is null or lower(e) = lower(cast(:etiquette as String)))
            """,
            countQuery = """
            select count(distinct t) from Tache t
            left join t.assigne a
            left join t.etiquettes e
            where (:statut is null or t.statut = :statut)
              and (:priorite is null or t.priorite = :priorite)
              and (:idAssigne is null or a.id = :idAssigne)
              and (cast(:mot as String) is null or lower(t.titre) like lower(concat('%', cast(:mot as String), '%')))
              and (cast(:etiquette as String) is null or lower(e) = lower(cast(:etiquette as String)))
            """)
    Page<Tache> rechercherParPage(@Param("statut") Statut statut,
                                  @Param("priorite") Priorite priorite,
                                  @Param("idAssigne") Long idAssigne,
                                  @Param("mot") String mot,
                                  @Param("etiquette") String etiquette,
                                  Pageable page);
}