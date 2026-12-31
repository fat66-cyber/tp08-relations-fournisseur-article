package org.sebsy.compta.app;

import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;
import java.util.function.Supplier;

/**
 * TP 07, question 7: the four persist/merge scenarios, with the statements each one sends.
 * The SQL itself is printed by the org.hibernate.SQL logger; the count comes from statistics.
 */
public final class PersistOuMerge {

    public static void main(String[] args) {
        var emf = Jpa.factory();
        var stats = Jpa.statistiques(emf);
        try {
            Fournisseur neuf1 = new Fournisseur("Scénario persist", Adresse.ville("Nantes"));
            scenario("1. persist(neuf)", stats, () -> {
                emf.runInTransaction(em -> em.persist(neuf1));
                return "id=" + neuf1.getId();
            });

            Fournisseur neuf2 = new Fournisseur("Scénario merge", Adresse.ville("Nantes"));
            Fournisseur[] copie = new Fournisseur[1];
            scenario("2. merge(neuf)", stats, () -> {
                copie[0] = emf.callInTransaction(em -> em.merge(neuf2));
                return "argument.id=" + neuf2.getId() + ", copie.id=" + copie[0].getId()
                        + ", même objet : " + (copie[0] == neuf2);
            });

            // neuf1 is now DETACHED: its transaction is over.
            scenario("3. persist(détaché)", stats, () -> {
                try {
                    emf.runInTransaction(em -> em.persist(neuf1));
                    return "aucune exception";
                } catch (RuntimeException e) {
                    return e.getClass().getName() + ": " + e.getMessage();
                }
            });

            neuf1.setNom("Scénario persist, renommé");
            scenario("4. merge(détaché)", stats, () -> {
                Fournisseur gere = emf.callInTransaction(em -> em.merge(neuf1));
                return "nom en base=" + gere.getNom() + ", même objet : " + (gere == neuf1);
            });

            emf.runInTransaction(em -> {
                em.remove(em.find(Fournisseur.class, neuf1.getId()));
                em.remove(em.find(Fournisseur.class, copie[0].getId()));
            });
        } finally {
            emf.close();
        }
    }

    private static void scenario(String titre, org.hibernate.stat.Statistics stats, Supplier<String> action) {
        stats.clear();
        String resultat = action.get();
        System.out.println(titre + " -> " + stats.getPrepareStatementCount() + " requête(s) ; " + resultat);
    }
}
