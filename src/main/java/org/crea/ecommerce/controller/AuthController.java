package org.crea.ecommerce.controller;


import org.crea.ecommerce.dto.JwtResponse;
import org.crea.ecommerce.dto.LoginRequest;
import org.crea.ecommerce.dto.SignupRequest;
import org.crea.ecommerce.model.User;
import org.crea.ecommerce.security.JwtUtils;
import org.crea.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            User user = userService.createUser(signUpRequest);
            return ResponseEntity.ok().body("Utilisateur créé avec succès! ID: " + user.getId());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de la création de l'utilisateur!");
        }
    }

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Optional<User> userOptional = userService.findByUsername(loginRequest.getUsername());

            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Utilisateur non trouvé!");
            }

            User user = userOptional.get();

            if (!userService.validatePassword(loginRequest.getPassword(), user.getPassword())) {
                return ResponseEntity.badRequest().body("Mot de passe incorrect!");
            }

            String jwt = jwtUtils.generateJwtToken(user.getUsername());

            return ResponseEntity.ok(new JwtResponse(jwt, user.getUsername(), user.getEmail()));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de l'authentification!");
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("API fonctionne correctement!");
    }
}