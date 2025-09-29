package org.crea.ecommerce.controller;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.service.ArticleService;
import org.crea.ecommerce.service.FavorisService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final FavorisService favorisService;

    public ArticleController(ArticleService articleService, FavorisService favorisService) {
        this.articleService = articleService;
        this.favorisService = favorisService;
    }

    /**
     * Afficher la liste de tous les articles
     */
    @GetMapping
    public String listerArticles(Model model, Authentication authentication) {
        List<Article> articles = articleService.obtenirTousLesArticles();
        model.addAttribute("articles", articles);

        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        // Si l'utilisateur est connecté, récupérer ses favoris pour l'affichage
        if (isAuthenticated) {
            String username = authentication.getName();
            model.addAttribute("currentUser", username);
            Set<Article> favoris = favorisService.obtenirFavoris(username);
            model.addAttribute("favoris", favoris);
        }

        return "liste-global-article";
    }

    /**
     * Rechercher des articles par nom
     */
    @GetMapping("/rechercher")
    public String rechercherArticles(@RequestParam(name = "nom", required = false) String nom,
                                   Model model,
                                   Authentication authentication) {
        List<Article> articles;

        if (nom != null && !nom.trim().isEmpty()) {
            articles = articleService.rechercherParNom(nom);
            model.addAttribute("recherche", nom);
        } else {
            articles = articleService.obtenirTousLesArticles();
        }

        model.addAttribute("articles", articles);

        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        // Si l'utilisateur est connecté, récupérer ses favoris
        if (isAuthenticated) {
            String username = authentication.getName();
            model.addAttribute("currentUser", username);
            Set<Article> favoris = favorisService.obtenirFavoris(username);
            model.addAttribute("favoris", favoris);
        }

        return "liste-global-article";
    }

    /**
     * Afficher le détail d'un article
     */
    @GetMapping("/{id}")
    public String afficherDetailArticle(@PathVariable Long id, Model model, Authentication authentication) {
        Article article = articleService.obtenirArticleParId(id);

        if (article == null) {
            return "redirect:/articles?error=Article non trouvé";
        }

        model.addAttribute("article", article);

        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        if (isAuthenticated) {
            model.addAttribute("currentUser", authentication.getName());
        }

        return "detail-article";
    }
}
