/**
 * Application Kanban Board : gestion des tâches d'une équipe, enregistrées en base avec Spring Data JPA.
 * <p>
 * Organisation en couches :
 * <ul>
 *   <li>{@link fr.codingfactory.kanban.model} : les entités et leurs règles métier ;</li>
 *   <li>{@link fr.codingfactory.kanban.repository} : l'accès à la base (Spring Data JPA) ;</li>
 *   <li>{@link fr.codingfactory.kanban.service} : les cas d'utilisation, chacun dans une transaction ;</li>
 *   <li>{@link fr.codingfactory.kanban.exception} : les refus métier ;</li>
 *   <li>{@link fr.codingfactory.kanban.config} : le menu console, la démonstration et l'affichage.</li>
 * </ul>
 * Le point d'entrée est {@link fr.codingfactory.kanban.KanbanApplication}.
 */
package fr.codingfactory.kanban;
