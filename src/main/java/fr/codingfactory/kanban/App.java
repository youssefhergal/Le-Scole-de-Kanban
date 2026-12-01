package fr.codingfactory.kanban;

import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;

/**
 * Point d'entrée de la démonstration KanbanBoard.
 */
public class App {

    public static void main(String[] args) {
        // Une seule classe générique pour les trois entités
        Repository<Utilisateur, Long> utilisateurs = new InMemoryRepository<>();
        Repository<Tache, Long> taches = new InMemoryRepository<>();
        Repository<Projet, Long> projets = new InMemoryRepository<>();

        System.out.println("KanbanBoard - TP1");
        System.out.println("Utilisateurs : " + utilisateurs.count()
                + ", tâches : " + taches.count()
                + ", projets : " + projets.count());
    }
}
