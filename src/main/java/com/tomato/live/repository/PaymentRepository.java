
package com.tomato.live.repository;

import com.tomato.live.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByOrder_Id(Long orderId);

    List<Payment> findAllByOrder_Id(Long orderId);
    List<Payment> findAllByOrder_IdIn(List<Long> orderIds);
    boolean existsByPaymentReference(String paymentReference);

    boolean existsByProviderTransactionId(String providerTransactionId);
}
