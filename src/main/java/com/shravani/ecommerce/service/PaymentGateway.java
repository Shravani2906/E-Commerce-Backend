package com.shravani.ecommerce.service;

import java.math.BigDecimal;

public interface PaymentGateway {

    String createPaymentLink(BigDecimal amount, Long orderId);
}
