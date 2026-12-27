
package com.tomato.live.service;

import com.tomato.live.dto.CreatePaymentRequest;
import com.tomato.live.dto.PaymentResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.Payment;
import com.tomato.live.exception.TrackingException;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.PaymentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {

        // 1. Find the order
        Order order = orderRepository.findByOrderCode(request.getOrderCode())
                .orElseThrow(() -> new TrackingException(
                        "Order not found: " + request.getOrderCode(),
                        HttpStatus.NOT_FOUND
                ));

        // 2. Prevent duplicate pending or successful payments
        boolean paymentAlreadyExists =
                paymentRepository.findAllByOrder_Id(order.getId())
                        .stream()
                        .anyMatch(payment ->
                                "PENDING".equals(payment.getPaymentStatus()) ||
                                        "SUCCESS".equals(payment.getPaymentStatus())
                        );

        if (paymentAlreadyExists) {
            throw new TrackingException(
                    "A pending or successful payment already exists for this order",
                    HttpStatus.CONFLICT
            );
        }

        // 3. Generate a unique payment reference
        String paymentReference =
                "PAY-" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase();

        // 4. Create payment
        Payment payment = new Payment();

        payment.setPaymentReference(paymentReference);
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus("PENDING");

        // 5. Save payment
        Payment savedPayment = paymentRepository.save(payment);

        // 6. Return response
        return convertToResponse(savedPayment);
    }

    private PaymentResponse convertToResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getPaymentReference(),
                payment.getOrder().getOrderCode(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getProviderTransactionId(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
