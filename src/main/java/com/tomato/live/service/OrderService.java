package com.tomato.live.service;

import com.tomato.live.dto.CreateOrderRequest;
import com.tomato.live.dto.OrderItemRequest;
import com.tomato.live.dto.OrderItemResponse;
import com.tomato.live.dto.OrderResponse;
import com.tomato.live.entity.FoodItem;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.OrderAssignment;
import com.tomato.live.entity.OrderItem;
import com.tomato.live.entity.OrderStatus;
import com.tomato.live.entity.Rider;
import com.tomato.live.entity.RiderStatus;
import com.tomato.live.entity.User;
import com.tomato.live.repository.FoodItemRepository;
import com.tomato.live.repository.OrderAssignmentRepository;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.RiderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;
    private final OrderAssignmentRepository assignmentRepository;
    private final RiderRepository riderRepository;

    public OrderService(
            OrderRepository orderRepository,
            FoodItemRepository foodItemRepository,
            UserRepository userRepository,
            OrderAssignmentRepository assignmentRepository,
            RiderRepository riderRepository) {

        this.orderRepository = orderRepository;
        this.foodItemRepository = foodItemRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.riderRepository = riderRepository;
    }

    @Transactional
    public OrderResponse createOrder(
            String customerEmail,
            String idempotencyKey,
            CreateOrderRequest request) {

        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid Idempotency-Key header is required"
            );
        }

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        var existingOrder = orderRepository
                .findByCustomerIdAndIdempotencyKey(
                        customer.getId(),
                        idempotencyKey
                );

        if (existingOrder.isPresent()) {
            return convertToResponse(existingOrder.get());
        }

        Order order = new Order();

        order.setOrderCode(
                "ORD-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        order.setCustomerId(customer.getId());
        order.setStatus(OrderStatus.PLACED);
        order.setIdempotencyKey(idempotencyKey);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            FoodItem foodItem = foodItemRepository
                    .findById(itemRequest.getFoodItemId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Food item not found: "
                                    + itemRequest.getFoodItemId()
                    ));

            if (!foodItem.isAvailable()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        foodItem.getName() + " is currently unavailable"
                );
            }

            if (itemRequest.getQuantity() == null
                    || itemRequest.getQuantity() < 1) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Quantity must be at least 1"
                );
            }

            BigDecimal itemTotal = foodItem.getPrice()
                    .multiply(BigDecimal.valueOf(
                            itemRequest.getQuantity()
                    ));

            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();

            orderItem.setFoodItemId(foodItem.getId());
            orderItem.setFoodName(foodItem.getName());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(foodItem.getPrice());

            order.addItem(orderItem);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        return convertToResponse(savedOrder);
    }

    @Transactional
    public Order updateOrderStatus(
            String orderCode,
            OrderStatus newStatus) {

        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        OrderStatus currentStatus = order.getStatus();

        boolean validTransition = switch (currentStatus) {
            case PLACED ->
                    newStatus == OrderStatus.ACCEPTED
                            || newStatus == OrderStatus.CANCELLED;

            case ACCEPTED ->
                    newStatus == OrderStatus.PREPARING
                            || newStatus == OrderStatus.CANCELLED;

            case PREPARING ->
                    newStatus == OrderStatus.READY;

            case READY ->
                    newStatus == OrderStatus.PICKED_UP;

            case PICKED_UP ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition"
            );
        }

        /*
         * Release rider capacity only when the order
         * reaches a terminal status.
         */
        if (newStatus == OrderStatus.DELIVERED
                || newStatus == OrderStatus.CANCELLED) {

            releaseRiderCapacity(order);
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }

    private void releaseRiderCapacity(Order order) {

        OrderAssignment assignment = assignmentRepository
                .findByOrderIdForUpdate(order.getId())
                .orElse(null);

        // No rider was assigned to this order.
        if (assignment == null) {
            return;
        }

        // Prevent releasing the same assignment twice.
        if (!"ASSIGNED".equals(assignment.getStatus())) {
            return;
        }

        Rider rider = riderRepository
                .findByIdForUpdate(assignment.getRiderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assigned rider not found"
                ));

        if (rider.getCurrentOrderCount() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rider capacity count is inconsistent"
            );
        }

        rider.setCurrentOrderCount(
                rider.getCurrentOrderCount() - 1
        );

        // Keep OFFLINE status if the rider was manually taken offline.
        if (rider.getStatus() != RiderStatus.OFFLINE) {

            if (rider.getCurrentOrderCount() == 0) {
                rider.setStatus(RiderStatus.AVAILABLE);
            } else {
                rider.setStatus(RiderStatus.BUSY);
            }
        }

        assignment.setStatus(
                order.getStatus() == OrderStatus.PICKED_UP
                        ? "COMPLETED"
                        : "CANCELLED"
        );

        riderRepository.save(rider);
        assignmentRepository.save(assignment);
    }

    private OrderResponse convertToResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setOrderCode(order.getOrderCode());
        response.setCustomerId(order.getCustomerId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem item : order.getItems()) {

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setFoodItemId(item.getFoodItemId());
            itemResponse.setFoodName(item.getFoodName());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setPrice(item.getPrice());

            itemResponses.add(itemResponse);
        }

        response.setItems(itemResponses);

        return response;
    }
}