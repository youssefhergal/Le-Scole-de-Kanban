package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * US-5 : la relation Projet / Tache, sur une vraie base H2 en mémoire.
 */
@DataJpaTest
class ProjetRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ProjetRepository projets;

    @Autowired
    private TacheRepository taches;

    private Long idSite;
    private Long idOutil;
    private Long idCommentaire;
    private Long idChangement;

    @BeforeEach
    void setUp() {
        Utilisateur alice = em.persist(new Utilisateur("Alice", "alice@test.fr"));
        Projet site = em.persist(new Projet("Site web"));
        Projet outil = em.persist(new Projet("Outil interne"));

        Tache accueil = new Tache("Page d'accueil", Priorite.HAUTE);
        accueil.ajouterEtiquette("front");
        accueil.changerStatut(Statut.EN_COURS);
        Commentaire commentaire = accueil.commenter(alice, "En cours");
        site.ajouterTache(accueil);
        em.persist(accueil);

        Tache script = new Tache("Script", Priorite.BASSE);
        outil.ajouterTache(script);
        em.persist(script);

        em.persist(new Tache("Sans projet", Priorite.BASSE));
        em.flush();

        idSite = site.getId();
        idOutil = outil.getId();
        idCommentaire = commentaire.getId();
        idChangement = em.getEntityManager()
                .createQuery("select c.id from ChangementStatut c", Long.class)
                .getSingleResult();
        em.clear();
    }

    @Test
    void findByProjetId_neRenvoieQueLesTachesDuProjet() {
        assertThat(taches.findByProjetIdOrderById(idSite))
                .extracting(Tache::getTitre)
                .containsExactly("Page d'accueil");
    }

    @Test
    void supprimerUnProjet_supprimeSesTachesEtLeursDonnees() {
        projets.delete(projets.findById(idSite).orElseThrow());
        em.flush();
        em.clear();

        assertThat(projets.findById(idSite)).isEmpty();
        assertThat(taches.findAll())
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder("Script", "Sans projet");
        assertThat(em.find(Commentaire.class, idCommentaire)).isNull();
        assertThat(em.find(ChangementStatut.class, idChangement)).isNull();
    }

    @Test
    void changerDeProjet_conserveLaTacheDansLeNouveauProjet() {
        Tache accueil = taches.findByProjetIdOrderById(idSite).getFirst();
        projets.findById(idOutil).orElseThrow().ajouterTache(accueil);
        em.flush();
        em.clear();

        assertThat(taches.findByProjetIdOrderById(idSite)).isEmpty();
        assertThat(taches.findByProjetIdOrderById(idOutil)).hasSize(2);
    }
}
