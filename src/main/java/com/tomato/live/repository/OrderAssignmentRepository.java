package com.tomato.live.repository;

import com.tomato.live.entity.OrderAssignment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderAssignmentRepository
        extends JpaRepository<OrderAssignment, Long> {

    Optional<OrderAssignment> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);

    List<OrderAssignment> findByRiderId(Long riderId);

    List<OrderAssignment> findByStatus(String status);
    List<OrderAssignment> findAllByOrderIdIn(List<Long> orderIds);
    @Query("""
        SELECT a
        FROM OrderAssignment a
        JOIN Order o ON o.id = a.orderId
        WHERE o.orderCode = :orderCode
    """)
    Optional<OrderAssignment> findByOrderCode(
            @Param("orderCode") String orderCode
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a
        FROM OrderAssignment a
        WHERE a.orderId = :orderId
    """)
    Optional<OrderAssignment> findByOrderIdForUpdate(
            @Param("orderId") Long orderId
    );
}