package org.crea.ecommerce.repository;

import org.crea.ecommerce.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    // Rechercher des articles par nom (insensible à la casse)
    List<Article> findByNomContainingIgnoreCase(String nom);

    // Trouver les articles avec un stock disponible
    @Query("SELECT a FROM Article a WHERE a.stock > 0")
    List<Article> findArticlesEnStock();

    // Trouver les articles par plage de prix
    @Query("SELECT a FROM Article a WHERE a.prix BETWEEN :prixMin AND :prixMax")
    List<Article> findByPrixBetween(@Param("prixMin") java.math.BigDecimal prixMin,
                                   @Param("prixMax") java.math.BigDecimal prixMax);
}
