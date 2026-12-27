
package com.tomato.live.repository;

import com.tomato.live.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderCode(String orderCode);
    List<Order> findByIdempotencyKeyStartingWith(String prefix);
    List<Order> findByCustomerId(Long customerId);

    Optional<Order> findByCustomerIdAndIdempotencyKey(
            Long customerId,
            String idempotencyKey
    );
}
