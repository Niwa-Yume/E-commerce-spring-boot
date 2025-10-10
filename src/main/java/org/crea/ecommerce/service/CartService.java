package org.crea.ecommerce.service;

import org.crea.ecommerce.model.Article;
import org.crea.ecommerce.model.CartItem;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.util.*;

@Service
@SessionScope
public class CartService {
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public void addArticle(Article article, int quantity) {
        if (article == null || quantity <= 0) return;
        CartItem existing = items.get(article.getId());
        if (existing == null) {
            items.put(article.getId(), new CartItem(article, quantity));
        } else {
            existing.setQuantity(existing.getQuantity() + quantity);
        }
    }

    public void removeArticle(Long articleId) {
        if (articleId != null) {
            items.remove(articleId);
        }
    }

    public void updateQuantity(Long articleId, int quantity) {
        if (articleId == null) return;
        CartItem item = items.get(articleId);
        if (item == null) return;
        if (quantity <= 0) {
            items.remove(articleId);
        } else {
            item.setQuantity(quantity);
        }
    }

    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal getTotalPrice() {
        return items.values().stream()
                .map(i -> i.getArticle().getPrix().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}

