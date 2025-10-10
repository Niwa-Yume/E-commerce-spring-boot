package org.crea.ecommerce.model;

import java.math.BigDecimal;

public class CartItem {
    private Article article;
    private int quantity;

    public CartItem(Article article, int quantity) {
        this.article = article;
        this.quantity = quantity;
    }

    public Article getArticle() {
        return article;
    }

    public void setArticle(Article article) {
        this.article = article;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return article.getPrix().multiply(BigDecimal.valueOf(quantity));
    }
}

