package org.crea.ecommerce.repository;

import org.crea.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository; //

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Méthode pour charger l'utilisateur avec ses favoris (EAGER fetch)
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.favoris WHERE u.username = :username")
    Optional<User> findByUsernameWithFavoris(@Param("username") String username);
}