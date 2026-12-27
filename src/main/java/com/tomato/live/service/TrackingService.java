
package com.tomato.live.service;

import com.tomato.live.dto.TrackingResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.OrderAssignment;
import com.tomato.live.entity.Rider;
import com.tomato.live.exception.TrackingException;
import com.tomato.live.repository.OrderAssignmentRepository;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.RiderRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TrackingService {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double AVERAGE_SPEED_KMPH = 20.0;

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository orderAssignmentRepository;
    private final RiderRepository riderRepository;
    private final StringRedisTemplate redisTemplate;

    public TrackingService(
            OrderRepository orderRepository,
            OrderAssignmentRepository orderAssignmentRepository,
            RiderRepository riderRepository,
            StringRedisTemplate redisTemplate
    ) {
        this.orderRepository = orderRepository;
        this.orderAssignmentRepository = orderAssignmentRepository;
        this.riderRepository = riderRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional(readOnly = true)
    public TrackingResponse trackOrder(
            String orderCode,
            Double destinationLatitude,
            Double destinationLongitude
    ) {

        // 1. Find the order
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new TrackingException(
                        "Order not found: " + orderCode,
                        HttpStatus.NOT_FOUND
                ));

        // 2. Find the rider assignment
        OrderAssignment assignment =
                orderAssignmentRepository.findByOrderCode(orderCode)
                        .orElseThrow(() -> new TrackingException(
                                "No rider assigned to this order",
                                HttpStatus.NOT_FOUND
                        ));

        // 3. Find the assigned rider
        Rider rider = riderRepository.findById(
                assignment.getRiderId()
        ).orElseThrow(() -> new TrackingException(
                "Assigned rider not found",
                HttpStatus.NOT_FOUND
        ));

        // 4. Read rider's latest location from Redis
        String locationKey = "rider:location:" + rider.getId();

        Object latitudeValue = redisTemplate.opsForHash()
                .get(locationKey, "latitude");

        Object longitudeValue = redisTemplate.opsForHash()
                .get(locationKey, "longitude");

        Double riderLatitude = latitudeValue == null
                ? null
                : Double.valueOf(latitudeValue.toString());

        Double riderLongitude = longitudeValue == null
                ? null
                : Double.valueOf(longitudeValue.toString());

        // 5. Calculate distance and ETA
        Double distanceKm = null;
        Long estimatedTimeMinutes = null;

        if (riderLatitude != null && riderLongitude != null) {

            distanceKm = calculateDistance(
                    riderLatitude,
                    riderLongitude,
                    destinationLatitude,
                    destinationLongitude
            );

            estimatedTimeMinutes = calculateETA(distanceKm);
        }

        // 6. Get order status and delivery progress
        String orderStatus = order.getStatus().toString();
        String deliveryProgress = getDeliveryProgress(orderStatus);

        // 7. Return tracking response
        return new TrackingResponse(
                order.getOrderCode(),
                orderStatus,
                deliveryProgress,
                rider.getId(),
                rider.getName(),
                rider.getPhone(),
                rider.getStatus().toString(),
                riderLatitude,
                riderLongitude,
                distanceKm,
                estimatedTimeMinutes,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private String getDeliveryProgress(String status) {

        return switch (status) {
            case "PLACED", "PENDING" -> "ORDER_PLACED";
            case "ACCEPTED" -> "ORDER_ACCEPTED";
            case "PREPARING" -> "PREPARING";
            case "READY_FOR_PICKUP" -> "READY_FOR_PICKUP";
            case "PICKED_UP" -> "PICKED_UP";
            case "OUT_FOR_DELIVERY" -> "OUT_FOR_DELIVERY";
            case "DELIVERED" -> "DELIVERED";
            default -> status;
        };
    }

    private Double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2
    ) {

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(latDistance / 2) *
                        Math.sin(latDistance / 2) +
                        Math.cos(Math.toRadians(lat1)) *
                                Math.cos(Math.toRadians(lat2)) *
                                Math.sin(lonDistance / 2) *
                                Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        double distance = EARTH_RADIUS_KM * c;

        return BigDecimal.valueOf(distance)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Long calculateETA(double distanceKm) {

        double timeInMinutes =
                (distanceKm / AVERAGE_SPEED_KMPH) * 60.0;

        return (long) Math.ceil(timeInMinutes);
    }
}
