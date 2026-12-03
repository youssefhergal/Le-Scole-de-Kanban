package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * US-13 : l'historique des statuts (US-8) est bien enregistré avec la tâche et relu dans l'ordre.
 */
@DataJpaTest
class ChangementStatutRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ChangementStatutRepository changements;

    @Autowired
    private TacheRepository taches;

    private static List<String> transitions(List<ChangementStatut> historique) {
        return historique.stream()
                .map(c -> c.getAncienStatut() + "->" + c.getNouveauStatut())
                .toList();
    }

    @Test
    void historique_estEnregistreAvecLaTache_etRelu_duPlusAncienAuPlusRecent() {
        Tache tache = new Tache("Tâche suivie", Priorite.HAUTE);
        tache.faireAvancer();
        tache.faireAvancer();
        tache.changerStatut(Statut.EN_COURS);
        Long id = em.persistAndFlush(tache).getId();

        Tache autre = new Tache("Autre tâche", Priorite.BASSE);
        autre.faireAvancer();
        em.persistAndFlush(autre);
        em.clear();

        List<ChangementStatut> historique = changements.findByTacheIdOrderByDateChangementAscIdAsc(id);

        assertThat(transitions(historique))
                .containsExactly("A_FAIRE->EN_COURS", "EN_COURS->EN_REVUE", "EN_REVUE->EN_COURS");
        assertThat(historique).allSatisfy(c -> assertThat(c.getDateChangement()).isNotNull());
    }

    @Test
    void historique_estVide_pourUneTacheJamaisDeplacee() {
        Long id = em.persistAndFlush(new Tache("Immobile", Priorite.BASSE)).getId();
        em.clear();

        assertThat(changements.findByTacheIdOrderByDateChangementAscIdAsc(id)).isEmpty();
    }

    @Test
    void historique_estSupprimeAvecLaTache() {
        Tache tache = new Tache("À supprimer", Priorite.BASSE);
        tache.faireAvancer();
        tache.faireAvancer();
        Long id = em.persistAndFlush(tache).getId();
        em.clear();

        taches.deleteById(id);
        em.flush();

        assertThat(changements.count()).isZero();
    }
}
