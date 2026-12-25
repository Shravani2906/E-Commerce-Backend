package com.shravani.ecommerce.controller;

import com.shravani.ecommerce.dto.request.CreatePaymentRequest;
import com.shravani.ecommerce.dto.request.VerifyPaymentRequest;
import com.shravani.ecommerce.dto.response.PaymentResponse;
import com.shravani.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public PaymentResponse createPayment(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreatePaymentRequest request) {

        return paymentService.createPayment(
                userDetails.getUsername(), request);
    }


//    @PreAuthorize("hasRole('ADMIN')")
//    @PutMapping("/{paymentId}/status")
//    public PaymentResponse updatePaymentStatus(
//            @PathVariable Long paymentId,
//            @Valid @RequestBody UpdatePaymentStatusRequest request) {
//
//        return paymentService.updatePaymentStatus(paymentId, request);
//    }


    @GetMapping("/{paymentId}")
    public PaymentResponse getPaymentById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long paymentId) {

        return paymentService.getPaymentById(
                userDetails.getUsername(), paymentId);
    }

    @PostMapping("/verify")
    public PaymentResponse verifyPayment(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody VerifyPaymentRequest request) {

        return paymentService.verifyPayment(
                userDetails.getUsername(),
                request
        );
    }

}
