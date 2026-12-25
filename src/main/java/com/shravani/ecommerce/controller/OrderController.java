package com.shravani.ecommerce.controller;

import com.shravani.ecommerce.dto.request.PlaceOrderRequest;
import com.shravani.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.shravani.ecommerce.dto.response.OrderResponse;
import com.shravani.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponse placeOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PlaceOrderRequest request) {

        return orderService.placeOrder(userDetails.getUsername(), request);
    }

    @GetMapping
    public List<OrderResponse> getOrderHistory(
            @AuthenticationPrincipal UserDetails userDetails) {

        return orderService.getOrderHistory(userDetails.getUsername());
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        return orderService.getOrderById(
                userDetails.getUsername(), orderId);
    }

    @PutMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        return orderService.cancelOrder(userDetails.getUsername(), orderId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    public List<OrderResponse> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/{orderId}/status")
    public OrderResponse updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return orderService.updateOrderStatus(orderId, request);
    }
}
