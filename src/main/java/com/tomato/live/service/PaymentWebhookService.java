
package com.tomato.live.service;

import com.tomato.live.dto.PaymentResponse;
import com.tomato.live.dto.PaymentWebhookRequest;
import com.tomato.live.entity.Payment;
import com.tomato.live.entity.PaymentWebhookEvent;
import com.tomato.live.exception.TrackingException;
import com.tomato.live.repository.PaymentRepository;
import com.tomato.live.repository.PaymentWebhookEventRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentWebhookService {

    private final PaymentRepository paymentRepository;
    private final PaymentWebhookEventRepository eventRepository;

    public PaymentWebhookService(
            PaymentRepository paymentRepository,
            PaymentWebhookEventRepository eventRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public PaymentResponse processWebhook(PaymentWebhookRequest request) {

        // 1. Prevent duplicate webhook events
        if (eventRepository.existsByEventId(request.getEventId())) {
            throw new TrackingException(
                    "Duplicate webhook event: " + request.getEventId(),
                    HttpStatus.CONFLICT
            );
        }

        // 2. Find the payment
        Payment payment = paymentRepository
                .findByPaymentReference(request.getPaymentReference())
                .orElseThrow(() -> new TrackingException(
                        "Payment not found: " + request.getPaymentReference(),
                        HttpStatus.NOT_FOUND
                ));

        // 3. Verify the amount
        if (payment.getAmount().compareTo(request.getAmount()) != 0) {
            throw new TrackingException(
                    "Webhook amount does not match payment amount",
                    HttpStatus.BAD_REQUEST
            );
        }

        // 4. Check payment status
        if (!"PENDING".equals(payment.getPaymentStatus())) {
            throw new TrackingException(
                    "Payment has already been processed",
                    HttpStatus.CONFLICT
            );
        }

        // 5. Check provider transaction ID
        if (paymentRepository.existsByProviderTransactionId(
                request.getProviderTransactionId())) {

            throw new TrackingException(
                    "Provider transaction ID already exists",
                    HttpStatus.CONFLICT
            );
        }

        // 6. Update payment
        payment.setProviderTransactionId(
                request.getProviderTransactionId()
        );
        payment.setPaymentStatus(request.getStatus());

        Payment savedPayment = paymentRepository.save(payment);

        // 7. Store the processed webhook event
        PaymentWebhookEvent event = new PaymentWebhookEvent();

        event.setEventId(request.getEventId());
        event.setPaymentReference(request.getPaymentReference());
        event.setProviderTransactionId(
                request.getProviderTransactionId()
        );
        event.setEventStatus(request.getStatus());

        eventRepository.save(event);

        // 8. Return response
        return new PaymentResponse(
                savedPayment.getId(),
                savedPayment.getPaymentReference(),
                savedPayment.getOrder().getOrderCode(),
                savedPayment.getAmount(),
                savedPayment.getPaymentMethod(),
                savedPayment.getPaymentStatus(),
                savedPayment.getProviderTransactionId(),
                savedPayment.getCreatedAt(),
                savedPayment.getUpdatedAt()
        );
    }
}
