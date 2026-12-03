package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.ChargeUtilisateur;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.TacheEnRetard;
import fr.codingfactory.kanban.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * US-13 : les requêtes JPQL de statistiques (US-9) sur une vraie base H2 en mémoire.
 */
@DataJpaTest
class StatistiquesRepositoryTest {

    private static final LocalDate AUJOURD_HUI = LocalDate.now();

    @Autowired
    private TestEntityManager em;

    @Autowired
    private StatistiquesRepository statistiques;

    private Utilisateur alice;
    private Utilisateur bob;

    @BeforeEach
    void setUp() {
        alice = em.persist(new Utilisateur("Alice", "alice@test.fr"));
        bob = em.persist(new Utilisateur("Bob", "bob@test.fr"));
        em.persist(new Utilisateur("Chloé", "chloe@test.fr")); // aucune tâche
    }

    private Tache tache(String titre, Utilisateur assigne, LocalDate echeance, Statut... statuts) {
        Tache tache = new Tache(titre, null, Priorite.MOYENNE, echeance);
        tache.assigner(assigne);
        for (Statut statut : statuts) {
            tache.changerStatut(statut);
        }
        return em.persist(tache);
    }

    private void enregistrer() {
        em.flush();
        em.clear();
    }

    // ---------- charge par personne ----------

    @Test
    void chargeParPersonne_compteLesTachesNonTerminees_duPlusChargeAuMoinsCharge() {
        tache("A1", alice, null);
        tache("A2", alice, null, Statut.EN_COURS);
        tache("A3", alice, null, Statut.EN_COURS, Statut.EN_REVUE, Statut.TERMINEE); // terminée : ne compte pas
        tache("B1", bob, null);
        tache("B2", bob, null, Statut.EN_COURS);
        tache("B3", bob, null, Statut.EN_COURS, Statut.EN_REVUE);
        tache("Sans personne", null, null); // pas assignée : ne compte pour personne
        enregistrer();

        assertThat(statistiques.chargeParPersonne()).containsExactly(
                new ChargeUtilisateur("Bob", 3L),
                new ChargeUtilisateur("Alice", 2L));
    }

    @Test
    void chargeParPersonne_departageParNom_aEgalite() {
        tache("B1", bob, null);
        tache("A1", alice, null);
        enregistrer();

        assertThat(statistiques.chargeParPersonne()).containsExactly(
                new ChargeUtilisateur("Alice", 1L),
                new ChargeUtilisateur("Bob", 1L));
    }

    @Test
    void chargeParPersonne_estVide_sansTache() {
        enregistrer();

        assertThat(statistiques.chargeParPersonne()).isEmpty();
    }

    // ---------- tâches en retard ----------

    @Test
    void tachesEnRetard_echeancePasseeEtNonTerminee_dePlusAncienneAPlusRecente() {
        Tache recente = tache("En retard d'un jour", alice, AUJOURD_HUI.minusDays(1), Statut.EN_COURS);
        Tache ancienne = tache("En retard d'un mois", null, AUJOURD_HUI.minusMonths(1));
        tache("Terminée en retard", bob, AUJOURD_HUI.minusDays(3), Statut.EN_COURS, Statut.EN_REVUE, Statut.TERMINEE);
        tache("Pour aujourd'hui", bob, AUJOURD_HUI);
        tache("Pour demain", bob, AUJOURD_HUI.plusDays(1));
        tache("Sans échéance", bob, null);
        enregistrer();

        List<TacheEnRetard> retards = statistiques.tachesEnRetard();

        assertThat(retards).containsExactly(
                new TacheEnRetard(ancienne.getId(), "En retard d'un mois", AUJOURD_HUI.minusMonths(1), null),
                new TacheEnRetard(recente.getId(), "En retard d'un jour", AUJOURD_HUI.minusDays(1), "Alice"));
    }
}
