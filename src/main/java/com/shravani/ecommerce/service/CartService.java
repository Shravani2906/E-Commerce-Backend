package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.AddToCartRequest;
import com.shravani.ecommerce.dto.request.UpdateCartItemRequest;
import com.shravani.ecommerce.dto.response.CartResponse;

public interface CartService {

    CartResponse addToCart(String email, AddToCartRequest request);

    CartResponse getCart(String email);

    CartResponse updateCartItem(
            String email,
            Long itemId,
            UpdateCartItemRequest request
    );

    CartResponse removeCartItem(String email, Long itemId);
}
