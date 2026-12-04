/**
 * Cas d'utilisation de l'application. Chaque méthode publique des services Spring est une transaction :
 * les modifications faites sur les entités sont enregistrées à la fin de la méthode.
 * <p>
 * {@link fr.codingfactory.kanban.service.Statistiques} calcule en mémoire avec des streams ;
 * {@link fr.codingfactory.kanban.service.StatistiquesService} fait calculer la base (JPQL).
 */
package fr.codingfactory.kanban.service;
