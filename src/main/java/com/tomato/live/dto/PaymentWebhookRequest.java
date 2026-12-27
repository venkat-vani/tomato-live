
package com.tomato.live.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class PaymentWebhookRequest {

    @NotBlank(message = "Event ID is required")
    private String eventId;

    @NotBlank(message = "Payment reference is required")
    private String paymentReference;

    @NotBlank(message = "Provider transaction ID is required")
    private String providerTransactionId;

    @NotBlank(message = "Payment status is required")
    @Pattern(
            regexp = "SUCCESS|FAILED",
            message = "Payment status must be SUCCESS or FAILED"
    )
    private String status;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private BigDecimal amount;

    public PaymentWebhookRequest() {
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public String getProviderTransactionId() {
        return providerTransactionId;
    }

    public void setProviderTransactionId(String providerTransactionId) {
        this.providerTransactionId = providerTransactionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
