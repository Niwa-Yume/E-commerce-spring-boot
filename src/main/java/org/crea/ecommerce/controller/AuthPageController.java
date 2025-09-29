package org.crea.ecommerce.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auth")
public class AuthPageController {

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                          @RequestParam(value = "logout", required = false) String logout,
                          Model model, Authentication authentication) {
        if (error != null) {
            model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect.");
        }
        if (logout != null) {
            model.addAttribute("message", "Vous avez été déconnecté avec succès.");
        }

        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        if (isAuthenticated) {
            model.addAttribute("currentUser", authentication.getName());
        }

        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model, Authentication authentication) {
        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        if (isAuthenticated) {
            model.addAttribute("currentUser", authentication.getName());
        }

        return "register";
    }

    // Redirection pour compatibilité
    @GetMapping("/register")
    public String registerRedirect() {
        return "redirect:/auth/signup";
    }
}
