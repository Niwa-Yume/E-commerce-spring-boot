package org.crea.ecommerce.controller;

import org.crea.ecommerce.service.CartService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final CartService cartService;

    public GlobalModelAttributes(CartService cartService) {
        this.cartService = cartService;
    }

    @ModelAttribute("cartTotalQty")
    public int populateCartTotalQty() {
        // Total d'articles dans le panier (affiché dans la navbar)
        return cartService.getTotalQuantity();
    }

    @ModelAttribute("isAuthenticated")
    public boolean populateIsAuthenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated() &&
               !"anonymousUser".equals(authentication.getName());
    }

    @ModelAttribute("currentUser")
    public String populateCurrentUser(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() &&
            !"anonymousUser".equals(authentication.getName())) {
            return authentication.getName();
        }
        return null;
    }
}

