package org.sebsy.compta.domain;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SuppressionFournisseurTest {

    private final EntityManagerFactory emf = Jpa.factory();

    @Test
    void suppressionFournisseurAvecArticlesEstRefusee() {
        assertThatThrownBy(() ->
                emf.runInTransaction(em -> {
                    Fournisseur fournisseur =
                            em.find(Fournisseur.class, 1L);

                    em.remove(fournisseur);
                    em.flush();
                })
        ).isInstanceOf(RuntimeException.class);
    }
}