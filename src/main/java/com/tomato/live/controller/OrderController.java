package com.tomato.live.controller;

import com.tomato.live.dto.CreateOrderRequest;
import com.tomato.live.dto.OrderItemResponse;
import com.tomato.live.dto.OrderResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.OrderStatus;
import com.tomato.live.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create a new order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication authentication) {

        return orderService.createOrder(
                authentication.getName(),
                idempotencyKey,
                request
        );
    }

    // Update order status
    @PatchMapping("/{orderCode}/status")
    public OrderResponse updateOrderStatus(
            @PathVariable String orderCode,
            @RequestParam OrderStatus status) {

        Order order = orderService.updateOrderStatus(orderCode, status);

        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setOrderCode(order.getOrderCode());
        response.setCustomerId(order.getCustomerId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());

        response.setItems(
                order.getItems().stream().map(item -> {
                    OrderItemResponse itemResponse = new OrderItemResponse();

                    itemResponse.setFoodItemId(item.getFoodItemId());
                    itemResponse.setFoodName(item.getFoodName());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setPrice(item.getPrice());

                    return itemResponse;
                }).toList()
        );




        return response;
    }
}