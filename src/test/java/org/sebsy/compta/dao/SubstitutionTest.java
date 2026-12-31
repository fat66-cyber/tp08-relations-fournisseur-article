package org.sebsy.compta.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.sebsy.compta.dao.jdbc.FournisseurDaoJdbc;
import org.sebsy.compta.dao.jpa.FournisseurDaoJpa;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;
import java.util.stream.Stream;

/**
 * TP 07, question 5: the same assertions against both implementations. A test that only one
 * passes is a place where the contract is not respected "to the letter".
 * Runs against the compta database; every row it creates is deleted.
 */
class SubstitutionTest {

    static Stream<FournisseurDao> implementations() {
        return Stream.of(new FournisseurDaoJdbc(), new FournisseurDaoJpa());
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void lectures(FournisseurDao dao) {
        assertThat(dao.toutes()).hasSize(4);
        assertThat(dao.parId(2)).map(Fournisseur::getNom).contains("FDM SA");
        assertThat(dao.parId(999)).isEmpty();
        assertThat(dao.parNom("FDM SA")).map(Fournisseur::getId).contains(2L);
        assertThat(dao.parNom("Personne")).isEmpty();
        assertThat(dao.parVille("Nantes")).extracting(Fournisseur::getNom).containsExactly("Française d'Imports");
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void ecritures(FournisseurDao dao) {
        Fournisseur cree = dao.creer(new Fournisseur("Substitution " + dao.getClass().getSimpleName(), Adresse.ville("Nantes")));
        try {
            assertThat(cree.getId()).isNotNull();
            assertThat(dao.renommer(cree.getId(), cree.getNom() + " bis")).isTrue();
            assertThat(dao.parId(cree.getId())).map(Fournisseur::getNom).contains(cree.getNom() + " bis");
            assertThat(dao.renommer(999, "X")).isFalse();
            assertThat(dao.supprimer(cree.getId())).isTrue();
            assertThat(dao.supprimer(cree.getId())).isFalse();
        } finally {
            // Cleanup only: an assertion here would hide the failure that sent us here.
            dao.supprimer(cree.getId());
        }
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void unEchecTechniqueEstUnePersistenceFailure(FournisseurDao dao) {
        // Supplier 1 still has articles: fk_article_fournisseur (RESTRICT) refuses the DELETE.
        assertThatThrownBy(() -> dao.supprimer(1)).isInstanceOf(PersistenceFailure.class);
        // nom is UNIQUE.
        assertThatThrownBy(() -> dao.creer(new Fournisseur("FDM SA", Adresse.ville("Lille"))))
                .isInstanceOf(PersistenceFailure.class);
        assertThat(dao.toutes()).hasSize(4);
    }
}
