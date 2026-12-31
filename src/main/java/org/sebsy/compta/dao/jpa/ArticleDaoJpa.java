package org.sebsy.compta.dao.jpa;


import jakarta.persistence.EntityManagerFactory;
import org.sebsy.compta.dao.ArticleDao;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

import javax.swing.text.html.parser.Entity;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ArticleDaoJpa implements ArticleDao {

    private final EntityManagerFactory emf;


    @Override
    public Optional<Article> parId(long id) {
        return Optional.empty();
    }

    @Override
    public Optional<Article> parRef(String ref) {
        return Optional.empty();
    }

    @Override
    public List<Article> parFournisseur(long idFournisseur) {
        return List.of();
    }

    @Override
    public List<Article> plusCherQue(BigDecimal seuil) {
        return List.of();
    }

    @Override
    public Article creer(Article article, long idFournisseur) {
        return null;
    }

    @Override
    public int remiser(String motifDesignation, BigDecimal facteur) {
        return 0;
    }

    @Override
    public Optional<BigDecimal> prixMoyen() {
        return Optional.empty();
    }

    //constructeurs

    public ArticleDaoJpa(EntityManagerFactory emf) {
        this.emf = emf;
        return;
    }
    public ArticleDaoJpa(){
        this(Jpa.factory());
    }

}

