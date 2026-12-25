package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.PlaceOrderRequest;
import com.shravani.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.shravani.ecommerce.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(String email, PlaceOrderRequest request);

    List<OrderResponse> getOrderHistory(String email);

    OrderResponse getOrderById(String email, Long orderId);

    OrderResponse cancelOrder(String email, Long orderId);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request
    );
}
