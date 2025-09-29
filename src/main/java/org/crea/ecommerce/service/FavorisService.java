package org.crea.ecommerce.service;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.model.User;
import org.crea.ecommerce.repository.ArticleRepository;
import org.crea.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional
public class FavorisService {

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;

    public FavorisService(UserRepository userRepository, ArticleRepository articleRepository) {
        this.userRepository = userRepository;
        this.articleRepository = articleRepository;
    }

    /**
     * Ajouter un article aux favoris d'un utilisateur
     */
    public boolean ajouterAuxFavoris(String username, Long articleId) {
        System.out.println("=== DEBUG: Tentative d'ajout aux favoris ===");
        System.out.println("Username: " + username);
        System.out.println("Article ID: " + articleId);

        User user = userRepository.findByUsername(username).orElse(null);
        Article article = articleRepository.findById(articleId).orElse(null);

        System.out.println("User trouvé: " + (user != null ? user.getUsername() : "null"));
        System.out.println("Article trouvé: " + (article != null ? article.getNom() : "null"));

        if (user != null && article != null) {
            System.out.println("Avant ajout - Nombre de favoris: " + user.getFavoris().size());
            user.ajouterAuxFavoris(article);
            System.out.println("Après ajout - Nombre de favoris: " + user.getFavoris().size());

            userRepository.save(user);
            System.out.println("Utilisateur sauvegardé avec succès");
            return true;
        }
        System.out.println("Échec de l'ajout aux favoris");
        return false;
    }

    /**
     * Retirer un article des favoris d'un utilisateur
     */
    public boolean retirerDesFavoris(String username, Long articleId) {
        User user = userRepository.findByUsername(username).orElse(null);
        Article article = articleRepository.findById(articleId).orElse(null);

        if (user != null && article != null) {
            user.retirerDesFavoris(article);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    /**
     * Obtenir tous les favoris d'un utilisateur
     */
    public Set<Article> obtenirFavoris(String username) {
        User user = userRepository.findByUsernameWithFavoris(username).orElse(null);
        if (user != null) {
            return user.getFavoris();
        }
        return Set.of();
    }

    /**
     * Vérifier si un article est dans les favoris d'un utilisateur
     */
    public boolean estEnFavori(String username, Long articleId) {
        User user = userRepository.findByUsername(username).orElse(null);
        Article article = articleRepository.findById(articleId).orElse(null);

        return user != null && article != null && user.estEnFavori(article);
    }
}
