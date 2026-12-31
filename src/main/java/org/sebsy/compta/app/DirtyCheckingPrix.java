package org.sebsy.compta.app;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;
import java.math.BigDecimal;

/** TP 07, question 12: which setPrix calls produce an UPDATE on article 1 (74.99)? */
public final class DirtyCheckingPrix {

    public static void main(String[] args) {
        var emf = Jpa.factory();
        var stats = Jpa.statistiques(emf);
        try {
            for (String valeur : new String[] {"74.99", "74.990", "74.99000", "75.00", "74.99"}) {
                stats.clear();
                emf.runInTransaction(em -> em.find(Article.class, 1L).setPrix(new BigDecimal(valeur)));
                System.out.println("setPrix(" + valeur + ") -> " + stats.getEntityUpdateCount() + " UPDATE");
            }
        } finally {
            emf.close();
        }
    }
}
