package com.shravani.ecommerce.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

//@Component("RAZORPAY") registers this implementation in Spring.
@Component("RAZORPAY")
public class RazorpayGateway implements PaymentGateway{

    private final RazorpayClient razorpayClient;

    public RazorpayGateway(RazorpayClient razorpayClient) {
        this.razorpayClient = razorpayClient;
    }

    @Override
    public String createPaymentLink(BigDecimal amount, Long orderId) {

        try {
            BigDecimal amountInPaise = amount.multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP);

            JSONObject orderRequest = new JSONObject();

            orderRequest.put("amount", amountInPaise.longValue());
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "order_" + orderId);

            Order razorpayOrder = razorpayClient.orders.create(orderRequest);

            return razorpayOrder.get("id");

        } catch (RazorpayException exception) {
            throw new RuntimeException(
                    "Failed to create Razorpay order",
                    exception
            );
        }
    }
}
