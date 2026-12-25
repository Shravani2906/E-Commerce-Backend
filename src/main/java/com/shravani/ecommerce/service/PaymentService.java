package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.CreatePaymentRequest;
import com.shravani.ecommerce.dto.request.VerifyPaymentRequest;
import com.shravani.ecommerce.dto.response.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPayment(String email, CreatePaymentRequest request);

//    PaymentResponse updatePaymentStatus(
//            Long paymentId,
//            UpdatePaymentStatusRequest request
//    );

    PaymentResponse getPaymentById(String email, Long paymentId);

    PaymentResponse verifyPayment(
            String email,
            VerifyPaymentRequest request
    );
}
