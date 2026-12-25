package com.shravani.ecommerce.repository;

import com.shravani.ecommerce.model.Cart;
import com.shravani.ecommerce.model.CartItem;
import com.shravani.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    List<CartItem> findAllByCart(Cart cart);

    Optional<CartItem> findByIdAndCart(Long id, Cart cart);
}
