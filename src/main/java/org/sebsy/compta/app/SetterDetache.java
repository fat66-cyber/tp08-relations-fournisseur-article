package org.sebsy.compta.app;

import org.sebsy.compta.dao.FournisseurDao;
import org.sebsy.compta.dao.jpa.FournisseurDaoJpa;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

/** TP 07, questions 9 to 11: the setter on a detached entity, and its two corrections. */
public final class SetterDetache {

    public static void main(String[] args) {
        var emf = Jpa.factory();
        FournisseurDao dao = new FournisseurDaoJpa(emf);
        try {
            // The bug: parId's transaction is over, the entity is detached, nobody tracks it.
            Fournisseur f = dao.parId(3).orElseThrow();
            f.setNom("Dubois et Fils");
            System.out.println("après setter détaché : " + dao.parId(3).orElseThrow().getNom());

            // (a) Modify inside the transaction: the entity is managed, dirty checking writes it.
            //     One SELECT, one UPDATE, and nothing detached ever carries the change.
            emf.runInTransaction(em -> em.find(Fournisseur.class, 3L).setNom("Dubois et Fils"));
            System.out.println("correction (a)       : " + dao.parId(3).orElseThrow().getNom());

            // (b) Re-attach by merge in a new transaction: SELECT, copy of the detached state,
            //     UPDATE. Every field of `f` is copied, including stale ones.
            f.setNom("Dubois & Fils");
            emf.runInTransaction(em -> em.merge(f));
            System.out.println("correction (b)       : " + dao.parId(3).orElseThrow().getNom());
        } finally {
            emf.close();
        }
    }
}
