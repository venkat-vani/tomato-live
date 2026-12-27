
package com.tomato.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CreatePaymentRequest {

    @NotBlank(message = "Order code is required")
    private String orderCode;

    @NotBlank(message = "Payment method is required")
    @Pattern(
            regexp = "UPI|CARD|COD",
            message = "Payment method must be UPI, CARD, or COD"
    )
    private String paymentMethod;

    public CreatePaymentRequest() {
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
