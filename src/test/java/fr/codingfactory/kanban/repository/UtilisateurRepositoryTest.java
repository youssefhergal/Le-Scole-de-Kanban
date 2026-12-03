package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * US-13 : la requête d'unicité de l'email (US-3) sur une vraie base H2 en mémoire.
 */
@DataJpaTest
class UtilisateurRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private UtilisateurRepository utilisateurs;

    @Test
    void existsByEmailIgnoreCase_trouveLEmail_quelleQueSoitLaCasse() {
        em.persistAndFlush(new Utilisateur("Alice", "alice@test.fr"));
        em.clear();

        assertThat(utilisateurs.existsByEmailIgnoreCase("alice@test.fr")).isTrue();
        assertThat(utilisateurs.existsByEmailIgnoreCase("ALICE@Test.FR")).isTrue();
        assertThat(utilisateurs.existsByEmailIgnoreCase("bob@test.fr")).isFalse();
    }
}
