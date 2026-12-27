
package com.tomato.live.service;

import com.tomato.live.dto.DispatchRequest;
import com.tomato.live.dto.DispatchResponse;

import com.tomato.live.entity.Order;
import com.tomato.live.entity.Rider;
import com.tomato.live.entity.RiderStatus;
import com.tomato.live.entity.OrderAssignment;

import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.RiderRepository;
import com.tomato.live.repository.OrderAssignmentRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class DispatchService {

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final OrderAssignmentRepository assignmentRepository;
    private final StringRedisTemplate redisTemplate;

    public DispatchService(
            OrderRepository orderRepository,
            RiderRepository riderRepository,
            OrderAssignmentRepository assignmentRepository,
            StringRedisTemplate redisTemplate) {

        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public DispatchResponse assignNearestRider(DispatchRequest request) {

        // 1. Find order
        Order order = orderRepository
                .findByOrderCode(request.getOrderCode())
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        // 2. Prevent duplicate assignment
        if (assignmentRepository.existsByOrderId(order.getId())) {
            throw new RuntimeException("Order is already assigned");
        }

        // 3. Find riders with available capacity.
        // BUSY riders can also receive orders if capacity remains.
        List<Rider> availableRiders =
                riderRepository.findRidersWithAvailableCapacity(
                        List.of(
                                RiderStatus.AVAILABLE,
                                RiderStatus.BUSY
                        )
                );

        // 4. Calculate distance using Redis GPS locations
        List<Candidate> candidates = new ArrayList<>();

        for (Rider rider : availableRiders) {

            String key = "rider:location:" + rider.getId();

            Map<Object, Object> location =
                    redisTemplate.opsForHash().entries(key);

            if (location.isEmpty()) {
                continue;
            }

            Object latValue = location.get("latitude");
            Object lonValue = location.get("longitude");

            if (latValue == null || lonValue == null) {
                continue;
            }

            try {
                double latitude =
                        Double.parseDouble(latValue.toString());

                double longitude =
                        Double.parseDouble(lonValue.toString());

                double distance = calculateDistance(
                        request.getPickupLatitude(),
                        request.getPickupLongitude(),
                        latitude,
                        longitude
                );

                candidates.add(
                        new Candidate(rider.getId(), distance)
                );

            } catch (NumberFormatException exception) {
                // Ignore invalid GPS coordinates
            }
        }

        // 5. Select nearest rider first
        candidates.sort(
                Comparator.comparingDouble(Candidate::distance)
        );

        // 6. Lock rider and recheck capacity
        for (Candidate candidate : candidates) {

            Rider rider = riderRepository
                    .findByIdForUpdate(candidate.riderId())
                    .orElse(null);

            if (rider == null) {
                continue;
            }

            if (rider.getStatus() == RiderStatus.OFFLINE) {
                continue;
            }

            // Recheck capacity after acquiring database lock
            if (!rider.hasAvailableCapacity()) {
                continue;
            }

            // 7. Increase rider's active order count
            rider.setCurrentOrderCount(
                    rider.getCurrentOrderCount() + 1
            );

            // Rider remains BUSY while carrying orders
            rider.setStatus(RiderStatus.BUSY);

            riderRepository.save(rider);

            // 8. Create assignment
            OrderAssignment assignment =
                    new OrderAssignment();

            assignment.setOrderId(order.getId());
            assignment.setRiderId(rider.getId());
            assignment.setStatus("ASSIGNED");

            OrderAssignment savedAssignment =
                    assignmentRepository.saveAndFlush(assignment);

            // 9. Return assignment response
            return new DispatchResponse(
                    savedAssignment.getId(),
                    order.getId(),
                    order.getOrderCode(),
                    rider.getId(),
                    rider.getName(),
                    savedAssignment.getStatus(),
                    savedAssignment.getAssignedAt()
            );
        }

        throw new RuntimeException(
                "No available rider with capacity and valid GPS location"
        );
    }

    // Haversine distance in kilometers
    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final int EARTH_RADIUS = 6371;

        double latDistance =
                Math.toRadians(lat2 - lat1);

        double lonDistance =
                Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(latDistance / 2)
                        * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2)
                        * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS * c;
    }

    private record Candidate(Long riderId, double distance) {
    }
}
