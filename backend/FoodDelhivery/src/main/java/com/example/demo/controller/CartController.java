package com.example.demo.controller;

import com.example.demo.entity.Cart;
import com.example.demo.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    @GetMapping
    public Cart getCart() {
        return cartService.getCartByUser(getCurrentUserEmail());
    }

    @PostMapping("/add")
    public Cart addToCart(@RequestParam Long menuItemId, @RequestParam int quantity) {
        return cartService.addToCart(getCurrentUserEmail(), menuItemId, quantity);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public Cart removeFromCart(@PathVariable Long cartItemId) {
        return cartService.removeFromCart(getCurrentUserEmail(), cartItemId);
    }

    @DeleteMapping("/clear")
    public void clearCart() {
        cartService.clearCart(getCurrentUserEmail());
    }
}
