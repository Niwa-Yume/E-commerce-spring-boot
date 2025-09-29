package org.crea.ecommerce.service;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ArticleService {

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    /**
     * Récupérer tous les articles
     */
    public List<Article> obtenirTousLesArticles() {
        return articleRepository.findAll();
    }

    /**
     * Récupérer un article par son ID
     */
    public Article obtenirArticleParId(Long id) {
        Optional<Article> article = articleRepository.findById(id);
        return article.orElse(null);
    }

    /**
     * Rechercher des articles par nom (contient)
     */
    public List<Article> rechercherParNom(String nom) {
        return articleRepository.findByNomContainingIgnoreCase(nom);
    }

    /**
     * Sauvegarder un article
     */
    public Article sauvegarder(Article article) {
        return articleRepository.save(article);
    }

    /**
     * Supprimer un article
     */
    public void supprimerArticle(Long id) {
        articleRepository.deleteById(id);
    }

    /**
     * Vérifier si un article existe
     */
    public boolean articleExiste(Long id) {
        return articleRepository.existsById(id);
    }
}
