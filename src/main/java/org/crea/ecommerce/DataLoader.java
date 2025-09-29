package org.crea.ecommerce;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.model.User;
import org.crea.ecommerce.repository.ArticleRepository;
import org.crea.ecommerce.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(ArticleRepository articleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Créer un utilisateur de test si aucun n'existe
        if (userRepository.count() == 0) {
            User testUser = new User();
            testUser.setUsername("testuser");
            testUser.setEmail("test@boiscraft.com");
            testUser.setPassword(passwordEncoder.encode("password123"));
            userRepository.save(testUser);
            System.out.println("Utilisateur de test créé: testuser / password123");
        }

        // Créer les articles si aucun n'existe
        if (articleRepository.count() == 0) {
            articleRepository.save(new Article(
                "Planche à découper classique",
                "Planche en bois de hêtre, idéale pour toutes vos découpes.",
                24.99,
                "https://images.unsplash.com/photo-1519864600265-abb23847ef2c"
            ));
            articleRepository.save(new Article(
                "Planche à découper avec rigole",
                "Planche en chêne avec rigole pour jus, parfaite pour la viande.",
                34.99,
                "https://images.unsplash.com/photo-1504674900247-0877df9cc836"
            ));
            articleRepository.save(new Article(
                "Planche à découper design",
                "Planche en noyer, finition huilée, look moderne.",
                44.99,
                "https://images.unsplash.com/photo-1464983953574-0892a716854b"
            ));
        }
    }
}
