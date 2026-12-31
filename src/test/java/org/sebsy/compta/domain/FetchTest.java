package org.sebsy.compta.domain;


import jakarta.persistence.EntityManagerFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;


public class FetchTest {
    private final EntityManagerFactory emf = Jpa.factory();
    private final Statistics stats = Jpa.statistiques(emf);

    @Test
    void mesurerChargementFournisseur() {
        // Cas 1 : find
        stats.clear();
        emf.runInTransaction(em ->
                em.find(Article.class, 1L)
        );
        System.out.println("FIND : " + stats.getPrepareStatementCount());

        // Cas 2 : JPQL
        stats.clear();
        emf.runInTransaction(em ->
                em.createQuery(
                        "select a from Article a", Article.class
                ).getResultList()
        );
        System.out.println("JPQL : " + stats.getPrepareStatementCount());

    }

    @Test
    void observerProxyFournisseur() {

        stats.clear();

        emf.runInTransaction(em -> {

            Article article = em.find(Article.class, 1L);

            System.out.println("Classe fournisseur : "
                    + article.getFournisseur().getClass());

            System.out.println("Requêtes après getFournisseur() : "
                    + stats.getPrepareStatementCount());

            System.out.println("ID fournisseur : "
                    + article.getFournisseur().getId());

            System.out.println("Requêtes après getId() : "
                    + stats.getPrepareStatementCount());

            System.out.println("Nom fournisseur : "
                    + article.getFournisseur().getNom());

            System.out.println("Requêtes après getNom() : "
                    + stats.getPrepareStatementCount());
        });
    }
    @Test
    void accederAuFournisseurApresFermetureTransaction() {

        Article article = emf.callInTransaction(em ->
                em.find(Article.class, 1L)
        );

        System.out.println("Article récupéré : " + article.getDesignation());

        try {
            System.out.println("Fournisseur : "
                    + article.getFournisseur().getNom());

        } catch (org.hibernate.LazyInitializationException e) {
            System.out.println("Erreur attendue : LazyInitializationException");
        }
    }
}

