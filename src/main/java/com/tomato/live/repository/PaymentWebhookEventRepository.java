
package com.tomato.live.repository;

import com.tomato.live.entity.PaymentWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;
public interface PaymentWebhookEventRepository
        extends JpaRepository<PaymentWebhookEvent, Long> {

    boolean existsByEventId(String eventId);

    List<PaymentWebhookEvent> findAllByPaymentReferenceIn(
            List<String> paymentReferences
    );

    Optional<PaymentWebhookEvent> findByEventId(String eventId);
}
