package org.sebsy.compta.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import jakarta.persistence.OneToMany;
import jakarta.persistence.FetchType;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
/**
 * A supplier, mapped on the existing {@code fournisseur} table. State at the end of TP 05.
 *
 * <p>The JDBC layer still uses this class: the annotations add a mapping, they remove nothing.
 * The two choices made in TP 02 (non-final class with a protected no-argument constructor,
 * {@code Long} identifier) are what the ORM requires.
 */
@Entity
@Table(name = "fournisseur")
public class Fournisseur {

    // IDENTITY matches the existing AUTO_INCREMENT column: the database assigns the key.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "fournisseur", fetch = FetchType.LAZY)
    private List<Article> articles = new ArrayList<>();

    // Mirrors VARCHAR(60) NOT NULL UNIQUE. VALIDATE does not compare lengths; the annotation
    // documents the column and is what a generated DDL would use.
    @Column(nullable = false, length = 60, unique = true)
    private String nom;

    // Three columns of this table. Without the override, the component codePostal would look
    // for a column named codePostal: "missing column [codePostal] in table [fournisseur]".
    @Embedded
    @AttributeOverride(name = "codePostal", column = @Column(name = "code_postal"))
    private Adresse adresse;

    protected Fournisseur() {
        // For Hibernate, which instantiates by reflection before setting the fields.
    }

    /** A supplier not yet saved: no identifier. */
    public Fournisseur(String nom, Adresse adresse) {
        this.nom = Objects.requireNonNull(nom, "nom is mandatory");
        this.adresse = Objects.requireNonNull(adresse, "adresse is mandatory");
    }

    /** A supplier read by the JDBC layer, identifier known. */
    public Fournisseur(Long id, String nom, Adresse adresse) {
        this(nom, adresse);
        this.id = id;
    }
    public void ajouterArticle(Article article) {
        Objects.requireNonNull(article, "article is mandatory");

        articles.add(article);
        article.setFournisseur(this);
    }


    public List<Article> getArticles() {
        return List.copyOf(articles);
    }
    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = Objects.requireNonNull(nom);
    }

    public Adresse getAdresse() {
        return adresse;
    }

    public void setAdresse(Adresse adresse) {
        this.adresse = Objects.requireNonNull(adresse);
    }

    /**
     * Identity on {@code nom}, a UNIQUE NOT NULL business key. The other side is read through
     * its getter, never its field: when it is a Hibernate proxy, its own fields stay null and
     * only the getter loads the real state.
     */
    @Override
    public boolean equals(Object other) {
        return other instanceof Fournisseur autre && nom.equals(autre.getNom());
    }

    @Override
    public int hashCode() {
        return nom.hashCode();
    }

    @Override
    public String toString() {
        return "Fournisseur[id=%s, nom=%s, ville=%s]".formatted(id, nom, adresse.ville());
    }
}
