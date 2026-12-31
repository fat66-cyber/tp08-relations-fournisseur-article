package org.sebsy.compta.domain;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
public class RelationsTest {
    private final EntityManagerFactory emf = Jpa.factory();

    @Test
    void fournisseurEtArticleSontAssocies() {
        emf.runInTransaction(em -> {
            Fournisseur fournisseur = em.find(Fournisseur.class, 1L);
            Article article = em.find(Article.class, 1L);

            assertThat(article.getFournisseur().getId())
                    .isEqualTo(fournisseur.getId());
        });
    }

    @Test
    void ajouterArticleSynchroniseLesDeuxCotes() {
        emf.runInTransaction(em -> {
            Fournisseur fournisseur = em.find(Fournisseur.class, 1L);
            Article article = em.find(Article.class, 1L);

            fournisseur.ajouterArticle(article);

            assertThat(fournisseur.getArticles()).contains(article);
            assertThat(article.getFournisseur()).isEqualTo(fournisseur);
        });
    }

    @Test
    void fournisseurPossedeQuatreArticles() {
        emf.runInTransaction(em -> {
            Fournisseur fournisseur = em.find(Fournisseur.class, 1L);

            assertThat(fournisseur.getArticles()).hasSize(4);
        });
    }

    @Test
    void hibernateGereLaCollectionArticles() throws Exception {
        emf.runInTransaction(em -> {
            Fournisseur fournisseur = em.find(Fournisseur.class, 1L);

            try {
                Field field = Fournisseur.class.getDeclaredField("articles");
                field.setAccessible(true);

                List<?> articlesHibernate = (List<?>) field.get(fournisseur);

                assertThat(articlesHibernate).isNotNull();
                assertThat(articlesHibernate).hasSize(4);
                assertThat(fournisseur.getArticles()).hasSize(4);

            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        });
    }

}
