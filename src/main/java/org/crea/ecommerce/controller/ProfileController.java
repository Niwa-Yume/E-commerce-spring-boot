package org.crea.ecommerce.controller;

import org.crea.ecommerce.model.User;
import org.crea.ecommerce.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public ProfileController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showProfile(Authentication authentication, Model model) {
        // Ajouter l'état d'authentification au modèle
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated() &&
                                 !authentication.getName().equals("anonymousUser");
        model.addAttribute("isAuthenticated", isAuthenticated);

        // Vérifier si l'utilisateur est connecté
        if (!isAuthenticated) {
            // Si pas connecté, rediriger vers login
            return "redirect:/auth/login";
        }

        String username = authentication.getName();
        model.addAttribute("currentUser", username);
        User user = userService.findByUsername(username);

        if (user == null) {
            // Si l'utilisateur n'existe pas, rediriger vers login
            return "redirect:/auth/login";
        }

        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@RequestParam("newUsername") String newUsername,
                              @RequestParam("currentPassword") String currentPassword,
                              @RequestParam("newPassword") String newPassword,
                              @RequestParam("confirmPassword") String confirmPassword,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {

        String currentUsername = authentication.getName();
        User user = userService.findByUsername(currentUsername);

        // Vérifier le mot de passe actuel
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Mot de passe actuel incorrect");
            return "redirect:/profile";
        }

        // Vérifier que les nouveaux mots de passe correspondent
        if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Les nouveaux mots de passe ne correspondent pas");
            return "redirect:/profile";
        }

        // Mettre à jour le nom d'utilisateur si changé
        if (!newUsername.equals(currentUsername)) {
            if (userService.findByUsername(newUsername) != null) {
                redirectAttributes.addFlashAttribute("error", "Ce nom d'utilisateur existe déjà");
                return "redirect:/profile";
            }
            user.setUsername(newUsername);
        }

        // Mettre à jour le mot de passe si fourni
        if (!newPassword.isEmpty()) {
            user.setPassword(passwordEncoder.encode(newPassword));
        }

        userService.save(user);
        redirectAttributes.addFlashAttribute("success", "Profil mis à jour avec succès");

        return "redirect:/profile";
    }
}
