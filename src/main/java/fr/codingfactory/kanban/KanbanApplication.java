package fr.codingfactory.kanban;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application Kanban Board (Spring Boot).
 * <p>
 * Au démarrage : création des données de démonstration si la base est vide
 * ({@link fr.codingfactory.kanban.config.DonneesDemo}), puis ouverture du menu console
 * ({@link fr.codingfactory.kanban.config.MenuConsole}).
 */
@SpringBootApplication
public class KanbanApplication {

    /**
     * Démarre l'application.
     *
     * @param args arguments Spring Boot, par exemple {@code --spring.profiles.active=postgres}
     */
    public static void main(String[] args) {
        SpringApplication.run(KanbanApplication.class, args);
    }
}