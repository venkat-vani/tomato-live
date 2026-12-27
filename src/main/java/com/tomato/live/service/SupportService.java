package com.tomato.live.service;

import com.tomato.live.dto.SupportChatRequest;
import com.tomato.live.dto.SupportChatResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.User;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SupportService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public SupportService(
            OrderRepository orderRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public SupportChatResponse chat(
            String email,
            SupportChatRequest request
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer account not found"));

        String message = request.getMessage()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Order tracking intent
        if (message.contains("track")
                || message.contains("order status")
                || message.contains("delivery status")
                || message.contains("where is my order")
                || message.contains("where is my food")) {

            String orderCode = request.getOrderCode();

            if (orderCode == null || orderCode.isBlank()) {
                Matcher matcher = Pattern
                        .compile("ORD-[A-Z0-9]+", Pattern.CASE_INSENSITIVE)
                        .matcher(request.getMessage());

                if (matcher.find()) {
                    orderCode = matcher.group().toUpperCase(Locale.ROOT);
                }
            }

            if (orderCode == null || orderCode.isBlank()) {
                return new SupportChatResponse(
                        "ORDER_TRACKING",
                        "Please provide your order code (for example, ORD-12345678) so I can check your order.",
                        null,
                        null
                );
            }

            Optional<Order> optionalOrder =
                    orderRepository.findByOrderCode(orderCode);

            if (optionalOrder.isEmpty()
                    || !optionalOrder.get().getCustomerId().equals(user.getId())) {

                return new SupportChatResponse(
                        "ORDER_TRACKING",
                        "I could not find that order in your account. Please check the order code.",
                        orderCode,
                        null
                );
            }

            Order order = optionalOrder.get();

            return new SupportChatResponse(
                    "ORDER_TRACKING",
                    "Your order " + order.getOrderCode()
                            + " currently has status: "
                            + order.getStatus()
                            + ".",
                    order.getOrderCode(),
                    order.getStatus().toString()
            );
        }

        // Delivery FAQ
        if (message.contains("delivery")
                || message.contains("deliver")
                || message.contains("late")) {

            return new SupportChatResponse(
                    "DELIVERY",
                    "Tomato Live processes orders and assigns available delivery riders. "
                            + "You can ask me to track your order using your order code.",
                    null,
                    null
            );
        }

        // Payment FAQ
        if (message.contains("payment")
                || message.contains("paid")
                || message.contains("refund")
                || message.contains("money")) {

            return new SupportChatResponse(
                    "PAYMENT",
                    "If your payment was successful but your order is not updated, "
                            + "please share your order code with our support team. "
                            + "Refund processing depends on the payment provider.",
                    null,
                    null
            );
        }

        // Cancellation FAQ
        if (message.contains("cancel")
                || message.contains("cancellation")) {

            return new SupportChatResponse(
                    "CANCELLATION",
                    "For cancellation assistance, please contact customer support "
                            + "with your order code. Cancellation availability depends "
                            + "on the current order status.",
                    null,
                    null
            );
        }

        // Greeting
        if (message.contains("hello")
                || message.contains("hi")
                || message.contains("hey")) {

            return new SupportChatResponse(
                    "GREETING",
                    "Hello! Welcome to Tomato Live support. "
                            + "I can help with order tracking, delivery, payments, and cancellations.",
                    null,
                    null
            );
        }

        // Fallback
        return new SupportChatResponse(
                "GENERAL",
                "I'm sorry, I couldn't understand your question. "
                        + "You can ask about order tracking, delivery, payment, or cancellation.",
                null,
                null
        );
    }
}