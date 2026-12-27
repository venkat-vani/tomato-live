
package com.tomato.live.repository;

import com.tomato.live.entity.Rider;
import com.tomato.live.entity.RiderStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiderRepository extends JpaRepository<Rider, Long> {

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

    List<Rider> findByStatus(RiderStatus status);
    List<Rider> findByEmailStartingWith(String prefix);
    // Find riders who have at least one available order slot.
    @Query("""
        SELECT r
        FROM Rider r
        WHERE r.currentOrderCount < r.maxCapacity
          AND r.status IN :statuses
        """)
    List<Rider> findRidersWithAvailableCapacity(
            @Param("statuses") List<RiderStatus> statuses
    );

    // Lock a rider row while assigning an order.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rider r WHERE r.id = :id")
    Optional<Rider> findByIdForUpdate(@Param("id") Long id);
}
