package org.sebsy.compta.dao.jpa;

import org.sebsy.compta.dao.FournisseurDao;
import org.sebsy.compta.dao.PersistenceFailure;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * JPA implementation of {@link FournisseurDao}. State at the end of TP 07.
 *
 * <p>Same contract as {@code FournisseurDaoJdbc}, to the letter, failures included: the JDBC
 * version reports a technical failure as a {@link PersistenceFailure}, so this one wraps every
 * {@link PersistenceException} the same way. A caller catching PersistenceFailure keeps working
 * whichever implementation it is given.
 *
 * <p>Each method is one unit of work: what it returns is DETACHED. A setter called on it
 * afterwards writes nothing; that is the contract of a DAO, not a defect.
 */
public class FournisseurDaoJpa implements FournisseurDao {

    private final EntityManagerFactory emf;

    public FournisseurDaoJpa() {
        this(Jpa.factory());
    }

    /** Receives its factory: a test can hand it another one (TP 14, Testcontainers). */
    public FournisseurDaoJpa(EntityManagerFactory emf) {
        this.emf = Objects.requireNonNull(emf);
    }

    @Override
    public Optional<Fournisseur> parId(long id) {
        // find returns null when absent; the contract says Optional.
        return tx("parId", em -> Optional.ofNullable(em.find(Fournisseur.class, id)));
    }

    @Override
    public Optional<Fournisseur> parNom(String nom) {
        return tx("parNom", em -> em.createQuery(
                        "select f from Fournisseur f where f.nom = :nom", Fournisseur.class)
                .setParameter("nom", nom)
                // Not getSingleResult(): it throws NoResultException for a normal outcome.
                .getResultStream()
                .findFirst());
    }

    @Override
    public List<Fournisseur> parVille(String ville) {
        // f.adresse.ville navigates into the embeddable: same table, no join.
        return tx("parVille", em -> em.createQuery(
                        "select f from Fournisseur f where f.adresse.ville = :ville order by f.nom", Fournisseur.class)
                .setParameter("ville", ville)
                .getResultList());
    }

    @Override
    public List<Fournisseur> toutes() {
        return tx("toutes", em -> em.createQuery(
                "select f from Fournisseur f order by f.id", Fournisseur.class).getResultList());
    }

    @Override
    public Fournisseur creer(Fournisseur fournisseur) {
        return tx("creer", em -> {
            // persist, not merge: the object is new. merge would insert a copy and leave the
            // argument transient, its id still null.
            em.persist(fournisseur);
            // IDENTITY: the INSERT has already run, the id is set on the argument itself.
            return fournisseur;
        });
    }

    @Override
    public boolean renommer(long id, String nouveauNom) {
        return tx("renommer", em -> {
            Fournisseur cible = em.find(Fournisseur.class, id);
            if (cible == null) {
                return false;
            }
            // Managed entity: the setter is enough, the UPDATE leaves at commit (dirty checking).
            cible.setNom(nouveauNom);
            return true;
        });
    }

    @Override
    public boolean supprimer(long id) {
        return tx("supprimer", em -> {
            Fournisseur cible = em.find(Fournisseur.class, id);
            if (cible == null) {
                return false;
            }
            // The DELETE leaves at commit. A supplier that still has articles violates
            // fk_article_fournisseur (RESTRICT): wrapped below, as in the JDBC version.
            em.remove(cible);
            return true;
        });
    }

    /**
     * One transaction per call, through the Jakarta Persistence 3.2 helper (begin, commit,
     * rollback on failure, close), and the same failure type as the JDBC implementation.
     */
    private <R> R tx(String description, Function<EntityManager, R> work) {
        try {
            return emf.callInTransaction(work);
        } catch (PersistenceException e) {
            throw new PersistenceFailure(description + " failed", e);
        }
    }
}
