package com.shravani.ecommerce.controller;

import com.shravani.ecommerce.dto.request.AddToCartRequest;
import com.shravani.ecommerce.dto.request.UpdateCartItemRequest;
import com.shravani.ecommerce.dto.response.CartResponse;
import com.shravani.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public CartResponse addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddToCartRequest request) {

        return cartService.addToCart(
                userDetails.getUsername(), request);
    }

    @GetMapping
    public CartResponse getCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        return cartService.getCart(userDetails.getUsername());
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateCartItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        return cartService.updateCartItem(
                userDetails.getUsername(), itemId, request);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeCartItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {

        return cartService.removeCartItem(
                userDetails.getUsername(), itemId);
    }
}
