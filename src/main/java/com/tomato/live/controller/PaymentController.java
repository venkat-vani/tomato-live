
package com.tomato.live.controller;

import com.tomato.live.dto.CreatePaymentRequest;
import com.tomato.live.dto.PaymentResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.Payment;
import com.tomato.live.exception.TrackingException;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.PaymentRepository;
import com.tomato.live.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentController(
            PaymentService paymentService,
            PaymentRepository paymentRepository,
            OrderRepository orderRepository
    ) {
        this.paymentService = paymentService;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // Create payment
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request
    ) {
        PaymentResponse response =
                paymentService.createPayment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get payment by ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId
    ) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new TrackingException(
                        "Payment not found: " + paymentId,
                        HttpStatus.NOT_FOUND
                ));

        return ResponseEntity.ok(toResponse(payment));
    }

    // Get payments by order code
    @GetMapping("/order/{orderCode}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByOrder(
            @PathVariable String orderCode
    ) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new TrackingException(
                        "Order not found: " + orderCode,
                        HttpStatus.NOT_FOUND
                ));

        List<PaymentResponse> responses =
                paymentRepository.findAllByOrder_Id(order.getId())
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }

    private PaymentResponse toResponse(Payment payment) {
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
