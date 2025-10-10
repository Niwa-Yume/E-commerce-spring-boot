package org.crea.ecommerce.controller;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.service.ArticleService;
import org.crea.ecommerce.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/panier")
public class CartController {

    private final CartService cartService;
    private final ArticleService articleService;

    public CartController(CartService cartService, ArticleService articleService) {
        this.cartService = cartService;
        this.articleService = articleService;
    }

    @GetMapping
    public String afficherPanier(Model model) {
        model.addAttribute("items", cartService.getItems());
        model.addAttribute("totalQty", cartService.getTotalQuantity());
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        return "panier";
    }

    @PostMapping("/ajouter/{id}")
    public String ajouterAuPanier(@PathVariable("id") Long id,
                                  @RequestParam(name = "quantite", defaultValue = "1") int quantite,
                                  @RequestParam(name = "redirect", required = false) String redirectUrl) {
        Article article = articleService.obtenirArticleParId(id);
        if (article != null && quantite > 0) {
            cartService.addArticle(article, quantite);
        }
        if (redirectUrl != null && !redirectUrl.isBlank()) {
            return "redirect:" + redirectUrl;
        }
        return "redirect:/panier";
    }

    @PostMapping("/modifier/{id}")
    public String modifierQuantite(@PathVariable("id") Long id,
                                   @RequestParam("quantite") int quantite) {
        cartService.updateQuantity(id, quantite);
        return "redirect:/panier";
    }

    @PostMapping("/supprimer/{id}")
    public String supprimerDuPanier(@PathVariable("id") Long id) {
        cartService.removeArticle(id);
        return "redirect:/panier";
    }

    @PostMapping("/vider")
    public String viderPanier() {
        cartService.clear();
        return "redirect:/panier";
    }
}

