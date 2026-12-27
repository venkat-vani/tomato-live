
package com.tomato.live;

import com.tomato.live.entity.*;
import com.tomato.live.repository.*;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class SimulatorTestDataCleanup {

    private static final String RIDER_PREFIX = "sim13-rider-";
    private static final String ORDER_PREFIX = "SIM13-";

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final OrderAssignmentRepository assignmentRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentWebhookEventRepository webhookRepository;
    private final StringRedisTemplate redisTemplate;

    public SimulatorTestDataCleanup(
            OrderRepository orderRepository,
            RiderRepository riderRepository,
            OrderAssignmentRepository assignmentRepository,
            PaymentRepository paymentRepository,
            PaymentWebhookEventRepository webhookRepository,
            StringRedisTemplate redisTemplate) {

        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.assignmentRepository = assignmentRepository;
        this.paymentRepository = paymentRepository;
        this.webhookRepository = webhookRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public void cleanup() {

        // Find only simulator-generated orders.
        List<Order> orders =
                orderRepository.findByIdempotencyKeyStartingWith(
                        ORDER_PREFIX
                );

        List<Long> orderIds = orders.stream()
                .map(Order::getId)
                .toList();

        if (!orderIds.isEmpty()) {

            // Find payments belonging to simulator orders.
            List<Payment> payments =
                    paymentRepository.findAllByOrder_IdIn(orderIds);

            List<String> paymentReferences = payments.stream()
                    .map(Payment::getPaymentReference)
                    .toList();

            // Delete webhook events before their payments.
            if (!paymentReferences.isEmpty()) {
                List<PaymentWebhookEvent> events =
                        webhookRepository.findAllByPaymentReferenceIn(
                                paymentReferences
                        );

                webhookRepository.deleteAll(events);
            }

            // Delete assignments before orders.
            List<OrderAssignment> assignments =
                    assignmentRepository.findAllByOrderIdIn(orderIds);

            assignmentRepository.deleteAll(assignments);

            // Delete payments before orders.
            paymentRepository.deleteAll(payments);

            // Order entity cascade removes associated order items.
            orderRepository.deleteAll(orders);
        }

        // Find only simulator-generated riders.
        List<Rider> riders =
                riderRepository.findByEmailStartingWith(
                        RIDER_PREFIX
                );

        for (Rider rider : riders) {
            redisTemplate.delete(
                    "rider:location:" + rider.getId()
            );
        }

        // Delete simulator riders.
        riderRepository.deleteAll(riders);
    }
}
