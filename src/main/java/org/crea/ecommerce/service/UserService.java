package org.crea.ecommerce.service;


import org.crea.ecommerce.dto.SignupRequest;
import org.crea.ecommerce.model.User;
import org.crea.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User createUser(SignupRequest signupRequest) {
        // Vérifier si l'utilisateur existe déjà
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            throw new RuntimeException("Erreur: Ce nom d'utilisateur existe déjà!");
        }

        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Erreur: Cet email est déjà utilisé!");
        }

        // Créer un nouvel utilisateur
        User user = new User(
                signupRequest.getUsername(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword())
        );

        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}