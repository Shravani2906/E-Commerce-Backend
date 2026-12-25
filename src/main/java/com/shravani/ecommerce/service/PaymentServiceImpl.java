
package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.CreatePaymentRequest;
import com.shravani.ecommerce.dto.request.VerifyPaymentRequest;
import com.shravani.ecommerce.dto.response.PaymentResponse;
import com.shravani.ecommerce.enums.PaymentMethod;
import com.shravani.ecommerce.enums.PaymentStatus;
import com.shravani.ecommerce.exception.BadRequestException;
import com.shravani.ecommerce.exception.ResourceNotFoundException;
import com.shravani.ecommerce.exception.UnauthorizedException;
import com.shravani.ecommerce.model.Order;
import com.shravani.ecommerce.model.Payment;
import com.shravani.ecommerce.model.User;
import com.shravani.ecommerce.repository.OrderRepository;
import com.shravani.ecommerce.repository.PaymentRepository;
import com.shravani.ecommerce.repository.UserRepository;

import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RazorpayGateway razorpayGateway;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            UserRepository userRepository,
            RazorpayGateway razorpayGateway) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.razorpayGateway = razorpayGateway;
    }

    @Override
    public PaymentResponse createPayment(
            String email,
            CreatePaymentRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Order order = orderRepository.findByIdAndUser(
                        request.getOrderId(), user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BadRequestException(
                    "Payment already exists for this order");
        }

        PaymentMethod paymentMethod;

        try {
            paymentMethod = PaymentMethod.valueOf(
                    request.getPaymentMethod().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadRequestException("Invalid payment method");
        }

        String razorpayOrderId = null;

        if (paymentMethod != PaymentMethod.COD) {
            razorpayOrderId = razorpayGateway.createPaymentLink(
                    order.getTotalAmount(),
                    order.getId()
            );
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentMethod(paymentMethod);
        payment.setRazorpayOrderId(razorpayOrderId);

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    @Override
    public PaymentResponse getPaymentById(
            String email,
            Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        if (!payment.getOrder().getUser().getEmail().equals(email)) {
            throw new ResourceNotFoundException("Payment not found");
        }

        return mapToResponse(payment);
    }

    @Override
    public PaymentResponse verifyPayment(
            String email,
            VerifyPaymentRequest request) {

        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        if (!payment.getOrder().getUser().getEmail().equals(email)) {
            throw new UnauthorizedException("Unauthorized payment access");
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BadRequestException("Payment already completed");
        }

        JSONObject attributes = new JSONObject();

        attributes.put("razorpay_order_id", request.getRazorpayOrderId());
        attributes.put("razorpay_payment_id", request.getRazorpayPaymentId());
        attributes.put("razorpay_signature", request.getRazorpaySignature());

        try {
            boolean isValid = Utils.verifyPaymentSignature(
                    attributes,
                    razorpaySecret
            );

            if (!isValid) {
                throw new BadRequestException("Invalid payment signature");
            }

            payment.setTransactionId(request.getRazorpayPaymentId());
            payment.setStatus(PaymentStatus.SUCCESS);

            Payment savedPayment = paymentRepository.save(payment);

            return mapToResponse(savedPayment);

        } catch (RazorpayException exception) {
            throw new BadRequestException("Payment verification failed");
        }
    }

    private PaymentResponse mapToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionId(payment.getTransactionId());
        response.setRazorpayOrderId(payment.getRazorpayOrderId());

        return response;
    }
}
