package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * US-13 : les requêtes de TacheRepository (US-4 recherche, US-10 comptage, US-11 tri et pagination),
 * exécutées sur une vraie base H2 en mémoire. Chaque test est annulé (rollback) à la fin.
 */
@DataJpaTest
class TacheRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private TacheRepository taches;

    private Utilisateur alice;
    private Utilisateur bob;

    /*
     * Jeu de données :
     *  - "Écrire le rapport"       HAUTE   EN_COURS  Alice  échéance J+5   étiquettes doc, urgent
     *  - "Corriger le bug login"   HAUTE   A_FAIRE   Bob    échéance J+1   étiquette bug
     *  - "Relire le rapport"       MOYENNE EN_REVUE  Alice  échéance J+10  étiquette doc
     *  - "Préparer la démo"        BASSE   A_FAIRE   —      sans échéance
     */
    @BeforeEach
    void setUp() {
        alice = em.persist(new Utilisateur("Alice", "alice@test.fr"));
        bob = em.persist(new Utilisateur("Bob", "bob@test.fr"));

        Tache rapport = new Tache("Écrire le rapport", null, Priorite.HAUTE, LocalDate.now().plusDays(5));
        rapport.assigner(alice);
        rapport.ajouterEtiquette("doc");
        rapport.ajouterEtiquette("urgent");
        rapport.changerStatut(Statut.EN_COURS);
        em.persist(rapport);

        Tache bug = new Tache("Corriger le bug login", null, Priorite.HAUTE, LocalDate.now().plusDays(1));
        bug.assigner(bob);
        bug.ajouterEtiquette("bug");
        em.persist(bug);

        Tache relecture = new Tache("Relire le rapport", null, Priorite.MOYENNE, LocalDate.now().plusDays(10));
        relecture.assigner(alice);
        relecture.ajouterEtiquette("doc");
        relecture.changerStatut(Statut.EN_COURS);
        relecture.changerStatut(Statut.EN_REVUE);
        em.persist(relecture);

        em.persist(new Tache("Préparer la démo", Priorite.BASSE));

        // tout est écrit en base puis le cache est vidé : les requêtes relisent vraiment la base
        em.flush();
        em.clear();
    }

    private static List<String> titres(List<Tache> liste) {
        return liste.stream().map(Tache::getTitre).toList();
    }

    // ---------- US-4 : recherches simples ----------

    @Test
    void findByStatut_neRetourneQueLesTachesDeCeStatut() {
        assertThat(titres(taches.findByStatut(Statut.A_FAIRE)))
                .containsExactlyInAnyOrder("Corriger le bug login", "Préparer la démo");
        assertThat(taches.findByStatut(Statut.TERMINEE)).isEmpty();
    }

    @Test
    void findByPriorite_neRetourneQueLesTachesDeCettePriorite() {
        assertThat(titres(taches.findByPriorite(Priorite.HAUTE)))
                .containsExactlyInAnyOrder("Écrire le rapport", "Corriger le bug login");
    }

    @Test
    void findByAssigneId_neRetourneQueLesTachesDeLaPersonne() {
        assertThat(titres(taches.findByAssigneId(alice.getId())))
                .containsExactlyInAnyOrder("Écrire le rapport", "Relire le rapport");
    }

    @Test
    void findByTitreContainingIgnoreCase_ignoreLaCasse() {
        assertThat(titres(taches.findByTitreContainingIgnoreCase("RAPPORT")))
                .containsExactlyInAnyOrder("Écrire le rapport", "Relire le rapport");
        assertThat(taches.findByTitreContainingIgnoreCase("inexistant")).isEmpty();
    }

    // ---------- US-4 : recherche multicritère ----------

    @Test
    void rechercher_sansCritere_retourneToutesLesTaches() {
        assertThat(taches.rechercher(null, null, null, null, null)).hasSize(4);
    }

    @Test
    void rechercher_combineLesCriteres() {
        List<Tache> resultat = taches.rechercher(null, Priorite.HAUTE, alice.getId(), "rapport", null);

        assertThat(titres(resultat)).containsExactly("Écrire le rapport");
    }

    @Test
    void rechercher_parEtiquette_ignoreLaCasse() {
        assertThat(titres(taches.rechercher(null, null, null, null, "DOC")))
                .containsExactlyInAnyOrder("Écrire le rapport", "Relire le rapport");
    }

    @Test
    void rechercher_neRenvoiePasDeDoublon_quandUneTacheAPlusieursEtiquettes() {
        // "Écrire le rapport" a 2 étiquettes : la jointure donnerait 2 lignes sans le "distinct"
        List<Tache> resultat = taches.rechercher(null, null, alice.getId(), null, null);

        assertThat(resultat).hasSize(2).doesNotHaveDuplicates();
    }

    // ---------- US-10 : comptage ----------

    @Test
    void countByAssigneIdAndStatut_compteLesTachesDeLaPersonneDansLeStatut() {
        assertThat(taches.countByAssigneIdAndStatut(alice.getId(), Statut.EN_COURS)).isEqualTo(1);
        assertThat(taches.countByAssigneIdAndStatut(alice.getId(), Statut.EN_REVUE)).isEqualTo(1);
        assertThat(taches.countByAssigneIdAndStatut(bob.getId(), Statut.EN_COURS)).isZero();
    }

    // ---------- US-11 : tri et pagination ----------

    @Test
    void findAll_avecTri_trieParEcheance_lesTachesSansEcheanceALaFin() {
        List<Tache> triees = taches.findAll(Sort.by(Sort.Order.asc("echeance").nullsLast()));

        assertThat(titres(triees)).containsExactly(
                "Corriger le bug login", "Écrire le rapport", "Relire le rapport", "Préparer la démo");
    }

    @Test
    void rechercherParPage_decoupeEnPages_etCompteLeTotal() {
        PageRequest premiere = PageRequest.of(0, 2, Sort.by("titre"));

        Page<Tache> page = taches.rechercherParPage(null, null, null, null, null, premiere);

        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(titres(page.getContent())).containsExactly("Corriger le bug login", "Préparer la démo");

        Page<Tache> suivante = taches.rechercherParPage(null, null, null, null, null, premiere.next());
        assertThat(titres(suivante.getContent())).containsExactly("Relire le rapport", "Écrire le rapport");
        assertThat(suivante.isLast()).isTrue();
    }

    @Test
    void rechercherParPage_appliqueLesCriteres_avantDeCompter() {
        Page<Tache> page = taches.rechercherParPage(null, null, null, null, "doc", PageRequest.of(0, 10));

        // 2 tâches, même si "Écrire le rapport" a 2 étiquettes (count distinct)
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(2);
    }
}
