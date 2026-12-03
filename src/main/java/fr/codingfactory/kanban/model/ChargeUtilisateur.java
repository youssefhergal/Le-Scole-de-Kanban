package fr.codingfactory.kanban.model;

/**
 * Nombre de tâches non terminées assignées à un utilisateur (projection JPQL).
 */
public record ChargeUtilisateur(String nom, Long nombreTaches) {
}