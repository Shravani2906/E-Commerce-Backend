
package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.AddToCartRequest;
import com.shravani.ecommerce.dto.request.UpdateCartItemRequest;
import com.shravani.ecommerce.dto.response.CartItemResponse;
import com.shravani.ecommerce.dto.response.CartResponse;
import com.shravani.ecommerce.exception.BadRequestException;
import com.shravani.ecommerce.exception.ResourceNotFoundException;
import com.shravani.ecommerce.model.Cart;
import com.shravani.ecommerce.model.CartItem;
import com.shravani.ecommerce.model.Product;
import com.shravani.ecommerce.model.User;
import com.shravani.ecommerce.repository.CartItemRepository;
import com.shravani.ecommerce.repository.CartRepository;
import com.shravani.ecommerce.repository.ProductRepository;
import com.shravani.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CartResponse addToCart(
            String email, AddToCartRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElse(null);

        int newQuantity = request.getQuantity();

        if (cartItem != null) {
            newQuantity += cartItem.getQuantity();
        } else {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
        }

        if (newQuantity > product.getQuantity()) {
            throw new BadRequestException(
                    "Requested quantity exceeds available stock");
        }

        cartItem.setQuantity(newQuantity);
        cartItemRepository.save(cartItem);

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse getCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        return buildCartResponse(cart);
    }

    private CartResponse buildCartResponse(Cart cart) {

        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());

        var items = cartItemRepository.findAllByCart(cart)
                .stream()
                .map(item -> {
                    CartItemResponse itemResponse = new CartItemResponse();

                    itemResponse.setProductId(item.getProduct().getId());
                    itemResponse.setProductName(item.getProduct().getName());
                    itemResponse.setPrice(item.getProduct().getPrice());
                    itemResponse.setQuantity(item.getQuantity());

                    BigDecimal subtotal = item.getProduct().getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

                    itemResponse.setSubtotal(subtotal);

                    return itemResponse;
                })
                .toList();

        BigDecimal totalPrice = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        response.setItems(items);
        response.setTotalPrice(totalPrice);

        return response;
    }

    @Override
    public CartResponse updateCartItem(
            String email,
            Long itemId,
            UpdateCartItemRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findByIdAndCart(itemId, cart)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart item not found"));

        Product product = cartItem.getProduct();

        if (request.getQuantity() > product.getQuantity()) {
            throw new BadRequestException("Insufficient product stock");
        }

        cartItem.setQuantity(request.getQuantity());
        cartItemRepository.save(cartItem);

        return buildCartResponse(cart);
    }

    @Override
    public CartResponse removeCartItem(String email, Long itemId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findByIdAndCart(itemId, cart)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart item not found"));

        cartItemRepository.delete(cartItem);

        return buildCartResponse(cart);
    }
}
