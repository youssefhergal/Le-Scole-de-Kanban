package fr.codingfactory.kanban;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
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

        taches.save(new Tache(1L, "Écrire la page de connexion", Priorite.HAUTE));

        // Recherche d'une tâche inexistante
        try {
            Tache tache = trouverTache(taches, 99L);
            System.out.println("Trouvée : " + tache);
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        // Transition interdite A_FAIRE -> TERMINEE
        try {
            trouverTache(taches, 1L).changerStatut(Statut.TERMINEE);
        } catch (KanbanException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static Tache trouverTache(Repository<Tache, Long> taches, Long id) {
        return taches.findById(id).orElseThrow(() -> new TacheIntrouvableException(id));
    }
}
