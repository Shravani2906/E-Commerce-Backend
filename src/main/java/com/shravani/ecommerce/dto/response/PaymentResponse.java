package com.shravani.ecommerce.dto.response;

import com.shravani.ecommerce.enums.PaymentMethod;
import com.shravani.ecommerce.enums.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PaymentResponse {

    private Long paymentId;
    private Long orderId;
    private BigDecimal amount;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private String transactionId;
    private String paymentUrl;
    private String razorpayOrderId;
}
