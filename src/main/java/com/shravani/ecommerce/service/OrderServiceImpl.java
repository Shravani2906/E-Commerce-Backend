
package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.PlaceOrderRequest;
import com.shravani.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.shravani.ecommerce.dto.response.OrderItemResponse;
import com.shravani.ecommerce.dto.response.OrderResponse;
import com.shravani.ecommerce.enums.OrderStatus;
import com.shravani.ecommerce.exception.BadRequestException;
import com.shravani.ecommerce.exception.ResourceNotFoundException;
import com.shravani.ecommerce.model.*;
import com.shravani.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            AddressRepository addressRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
    }

    @Override
    public OrderResponse placeOrder(String email, PlaceOrderRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Address address = addressRepository.findByIdAndUser(
                        request.getAddressId(), user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Address not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        List<CartItem> cartItems = cartItemRepository.findAllByCart(cart);

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PLACED);
        order.setTotalAmount(BigDecimal.ZERO);

        order.setDeliveryAddress(address);

        order.setDeliveryFullName(address.getFullName());
        order.setDeliveryPhoneNumber(address.getPhoneNumber());
        order.setDeliveryAddressLine(address.getAddressLine());
        order.setDeliveryCity(address.getCity());
        order.setDeliveryState(address.getState());
        order.setDeliveryPincode(address.getPincode());
        order.setDeliveryCountry(address.getCountry());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            order.getItems().add(orderItem);

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            totalAmount = totalAmount.add(subtotal);

            product.setQuantity(
                    product.getQuantity() - cartItem.getQuantity());

            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        cartItemRepository.deleteAll(cartItems);

        return mapToOrderResponse(savedOrder);
    }

    private OrderResponse mapToOrderResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setCreatedAt(order.getCreatedAt());
        response.setDeliveryFullName(order.getDeliveryFullName());
        response.setDeliveryPhoneNumber(order.getDeliveryPhoneNumber());
        response.setDeliveryAddressLine(order.getDeliveryAddressLine());
        response.setDeliveryCity(order.getDeliveryCity());
        response.setDeliveryState(order.getDeliveryState());
        response.setDeliveryPincode(order.getDeliveryPincode());
        response.setDeliveryCountry(order.getDeliveryCountry());

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem orderItem : order.getItems()) {

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setProductId(orderItem.getProduct().getId());
            itemResponse.setProductName(orderItem.getProduct().getName());
            itemResponse.setQuantity(orderItem.getQuantity());
            itemResponse.setPrice(orderItem.getPrice());

            BigDecimal subtotal = orderItem.getPrice()
                    .multiply(BigDecimal.valueOf(orderItem.getQuantity()));

            itemResponse.setSubtotal(subtotal);

            itemResponses.add(itemResponse);
        }

        response.setItems(itemResponses);

        return response;
    }

    @Override
    public List<OrderResponse> getOrderHistory(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        List<Order> orders =
                orderRepository.findByUserOrderByCreatedAtDesc(user);

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(mapToOrderResponse(order));
        }

        return responses;
    }

    @Override
    public OrderResponse getOrderById(String email, Long orderId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Order order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        return mapToOrderResponse(order);
    }

    @Override
    public OrderResponse cancelOrder(String email, Long orderId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Order order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED &&
                order.getStatus() != OrderStatus.CONFIRMED) {

            throw new BadRequestException(
                    "Order cannot be cancelled at this stage");
        }

        for (OrderItem orderItem : order.getItems()) {

            Product product = orderItem.getProduct();

            product.setQuantity(
                    product.getQuantity() + orderItem.getQuantity());

            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);

        Order cancelledOrder = orderRepository.save(order);

        return mapToOrderResponse(cancelledOrder);
    }

    private boolean isValidStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        if (currentStatus == OrderStatus.PLACED) {
            return newStatus == OrderStatus.CONFIRMED;
        }

        if (currentStatus == OrderStatus.CONFIRMED) {
            return newStatus == OrderStatus.SHIPPED;
        }

        if (currentStatus == OrderStatus.SHIPPED) {
            return newStatus == OrderStatus.DELIVERED;
        }

        return false;
    }

    @Override
    public List<OrderResponse> getAllOrders() {

        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new BadRequestException(
                    "Invalid order status transition: "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        return mapToOrderResponse(updatedOrder);
    }
}
