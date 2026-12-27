
package com.tomato.live;

import com.tomato.live.dto.CreateOrderRequest;
import com.tomato.live.dto.OrderItemRequest;
import com.tomato.live.dto.OrderResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.Rider;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.RiderRepository;
import com.tomato.live.service.OrderService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DispatchConcurrencySimulatorTest {

    @Autowired
    private RiderRepository riderRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // STEP 13.4: Add GPS locations for 100 riders

    @Test
    void addGpsLocationsFor100SimulatorRiders() {

        List<Rider> riders =
                riderRepository.findByEmailStartingWith("sim13-rider-");

        assertEquals(100, riders.size(),
                "Exactly 100 simulator riders must exist");

        double baseLatitude = 9.9252;
        double baseLongitude = 78.1198;

        for (int i = 0; i < riders.size(); i++) {

            Rider rider = riders.get(i);

            double latitude = baseLatitude + (i * 0.0001);
            double longitude = baseLongitude + (i * 0.0001);

            String redisKey = "rider:location:" + rider.getId();

            Map<String, String> location = new HashMap<>();

            location.put("latitude", String.valueOf(latitude));
            location.put("longitude", String.valueOf(longitude));

            redisTemplate.opsForHash().putAll(redisKey, location);
        }

        for (Rider rider : riders) {

            String redisKey = "rider:location:" + rider.getId();

            Object latitude =
                    redisTemplate.opsForHash().get(redisKey, "latitude");

            Object longitude =
                    redisTemplate.opsForHash().get(redisKey, "longitude");

            assertNotNull(latitude);
            assertNotNull(longitude);
        }

        System.out.println(
                "GPS locations successfully saved for 100 riders");
    }

    // STEP 13.5: Create 300 simulator orders

    @Test
    void create300SimulatorOrders() {

        String customerEmail = "customer1@gmail.com";

        Long foodItemId = 1L;

        int totalOrders = 300;

        Set<String> orderCodes = new HashSet<>();

        for (int i = 1; i <= totalOrders; i++) {

            String idempotencyKey =
                    String.format("SIM13-ORDER-%03d", i);

            CreateOrderRequest request = new CreateOrderRequest();

            OrderItemRequest item = new OrderItemRequest();

            item.setFoodItemId(foodItemId);
            item.setQuantity(1);

            request.setItems(List.of(item));

            OrderResponse response = orderService.createOrder(
                    customerEmail,
                    idempotencyKey,
                    request
            );

            assertNotNull(response.getOrderCode(),
                    "Order code must not be null");

            orderCodes.add(response.getOrderCode());
        }

        List<Order> simulatorOrders =
                orderRepository.findByIdempotencyKeyStartingWith(
                        "SIM13-ORDER-"
                );

        assertEquals(totalOrders, simulatorOrders.size(),
                "Exactly 300 simulator orders must exist");

        assertEquals(totalOrders, orderCodes.size(),
                "All 300 orders must have unique order codes");

        assertTrue(
                simulatorOrders.stream()
                        .allMatch(order -> order.getCustomerId() != null
                                && order.getTotalAmount() != null
                                && order.getTotalAmount().signum() > 0),
                "Every simulator order must have valid customer and amount"
        );

        System.out.println("-----------------------------------");
        System.out.println("STEP 13.5 COMPLETED");
        System.out.println("Total simulator orders: "
                + simulatorOrders.size());
        System.out.println("Unique order codes: "
                + orderCodes.size());
        System.out.println("-----------------------------------");
    }
}
