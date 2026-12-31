package org.sebsy.compta.domain;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;

/**
 * TP 07, question 6: one test per state, each asserting something observable.
 * Statements are counted by Hibernate's statistics (generate_statistics = true in Jpa),
 * not read from the log. Each test works on a supplier of its own, deleted afterwards.
 */
class EtatsTest {

    private final EntityManagerFactory emf = Jpa.factory();
    private final Statistics stats = Jpa.statistiques(emf);
    private Long id;

    @BeforeEach
    void creerUnFournisseurDeTest() {
        Fournisseur f = new Fournisseur("Etats " + System.nanoTime(), Adresse.ville("Angers"));
        emf.runInTransaction(em -> em.persist(f));
        id = f.getId();
        stats.clear();
    }

    @AfterEach
    void nettoyer() {
        emf.runInTransaction(em -> {
            Fournisseur f = em.find(Fournisseur.class, id);
            if (f != null) {
                em.remove(f);
            }
        });
    }

    @Test
    void transient_inconnuDuContexte() {
        Fournisseur neuf = new Fournisseur("Jamais persisté", Adresse.ville("Nantes"));
        emf.runInTransaction(em -> assertThat(em.contains(neuf)).isFalse());
        assertThat(neuf.getId()).isNull();
        assertThat(stats.getPrepareStatementCount()).isZero();
    }

    @Test
    void managed_unSetterSuffitAProduireUnUpdate() {
        emf.runInTransaction(em -> {
            Fournisseur f = em.find(Fournisseur.class, id);
            assertThat(em.contains(f)).isTrue();
            f.setNom(f.getNom() + " modifié");
        });
        assertThat(stats.getEntityUpdateCount()).isEqualTo(1);
    }

    @Test
    void detached_unSetterNeProduitAucunUpdate() {
        Fournisseur f = emf.callInTransaction(em -> em.find(Fournisseur.class, id));
        emf.runInTransaction(em -> assertThat(em.contains(f)).isFalse());

        f.setNom("Jamais écrit");

        assertThat(stats.getEntityUpdateCount()).isZero();
        String enBase = emf.callInTransaction(em -> em.find(Fournisseur.class, id).getNom());
        assertThat(enBase).isNotEqualTo("Jamais écrit");
    }

    @Test
    void removed_horsDuContexte_puisLigneSupprimeeAuCommit() {
        emf.runInTransaction(em -> {
            Fournisseur f = em.find(Fournisseur.class, id);
            em.remove(f);
            assertThat(em.contains(f)).isFalse();
            assertThat(stats.getEntityDeleteCount()).isZero();   // DELETE deferred to the flush
        });
        assertThat(stats.getEntityDeleteCount()).isEqualTo(1);
        Fournisseur relu = emf.callInTransaction(em -> em.find(Fournisseur.class, id));
        assertThat(relu).isNull();
    }
}
