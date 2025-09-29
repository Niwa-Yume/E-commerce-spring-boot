package org.crea.ecommerce.controller;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.service.FavorisService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/favoris")
public class FavorisController {

    private final FavorisService favorisService;

    public FavorisController(FavorisService favorisService) {
        this.favorisService = favorisService;
    }

    /**
     * Afficher la page des favoris
     */
    @GetMapping
    public String afficherFavoris(Model model, Authentication authentication) {
        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        if (!isAuthenticated) {
            return "redirect:/auth/login";
        }

        String username = authentication.getName();
        model.addAttribute("currentUser", username);
        Set<Article> favoris = favorisService.obtenirFavoris(username);
        model.addAttribute("favoris", favoris);
        return "favoris";
    }

    /**
     * API REST pour ajouter un article aux favoris
     */
    @PostMapping("/api/ajouter/{articleId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> ajouterAuxFavoris(
            @PathVariable Long articleId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401)
                .body(Map.of("success", false, "message", "Non authentifié"));
        }

        String username = authentication.getName();
        boolean success = favorisService.ajouterAuxFavoris(username, articleId);

        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Article ajouté aux favoris"));
        } else {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Erreur lors de l'ajout aux favoris"));
        }
    }

    /**
     * API REST pour retirer un article des favoris
     */
    @DeleteMapping("/api/retirer/{articleId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> retirerDesFavoris(
            @PathVariable Long articleId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401)
                .body(Map.of("success", false, "message", "Non authentifié"));
        }

        String username = authentication.getName();
        boolean success = favorisService.retirerDesFavoris(username, articleId);

        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Article retiré des favoris"));
        } else {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", "Erreur lors de la suppression des favoris"));
        }
    }

    /**
     * API REST pour vérifier si un article est en favoris
     */
    @GetMapping("/api/verifier/{articleId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> verifierFavori(
            @PathVariable Long articleId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.ok(Map.of("estFavori", false));
        }

        String username = authentication.getName();
        boolean estFavori = favorisService.estEnFavori(username, articleId);

        return ResponseEntity.ok(Map.of("estFavori", estFavori));
    }

    /**
     * API REST pour basculer le statut de favori d'un article
     */
    @PostMapping("/api/basculer/{articleId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> basculerFavori(
            @PathVariable Long articleId,
            Authentication authentication) {

        System.out.println("=== DEBUG: Basculer favori appelé ===");
        System.out.println("Article ID: " + articleId);
        System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));

        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("Utilisateur non authentifié");
            return ResponseEntity.status(401)
                .body(Map.of("success", false, "message", "Non authentifié"));
        }

        String username = authentication.getName();
        System.out.println("Username authentifié: " + username);

        boolean estActuellementFavori = favorisService.estEnFavori(username, articleId);
        System.out.println("Est actuellement favori: " + estActuellementFavori);

        boolean success;
        String message;

        if (estActuellementFavori) {
            success = favorisService.retirerDesFavoris(username, articleId);
            message = success ? "Article retiré des favoris" : "Erreur lors de la suppression";
        } else {
            success = favorisService.ajouterAuxFavoris(username, articleId);
            message = success ? "Article ajouté aux favoris" : "Erreur lors de l'ajout";
        }

        System.out.println("Opération réussie: " + success);
        System.out.println("Message: " + message);

        if (success) {
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", message,
                "estFavori", !estActuellementFavori
            ));
        } else {
            return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", message));
        }
    }
}
