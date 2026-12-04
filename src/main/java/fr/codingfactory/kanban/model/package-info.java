/**
 * Entités du tableau Kanban : {@link fr.codingfactory.kanban.model.Tache}, {@link fr.codingfactory.kanban.model.Utilisateur},
 * {@link fr.codingfactory.kanban.model.Projet}, {@link fr.codingfactory.kanban.model.Commentaire} et
 * {@link fr.codingfactory.kanban.model.ChangementStatut} (historique), ainsi que les énumérations
 * {@link fr.codingfactory.kanban.model.Statut} et {@link fr.codingfactory.kanban.model.Priorite}.
 * <p>
 * Les règles métier sont dans les entités elles-mêmes : par exemple, une tâche refuse les transitions
 * interdites et enregistre chacun de ses changements de statut.
 * Les records {@link fr.codingfactory.kanban.model.ChargeUtilisateur} et
 * {@link fr.codingfactory.kanban.model.TacheEnRetard} sont des projections remplies par des requêtes JPQL.
 */
package fr.codingfactory.kanban.model;
