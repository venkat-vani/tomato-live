
package com.tomato.live.dto;

import java.time.LocalDateTime;

public class DispatchResponse {

    private Long assignmentId;
    private Long orderId;
    private String orderCode;
    private Long riderId;
    private String riderName;
    private String status;
    private LocalDateTime assignedAt;

    public DispatchResponse(
            Long assignmentId,
            Long orderId,
            String orderCode,
            Long riderId,
            String riderName,
            String status,
            LocalDateTime assignedAt) {

        this.assignmentId = assignmentId;
        this.orderId = orderId;
        this.orderCode = orderCode;
        this.riderId = riderId;
        this.riderName = riderName;
        this.status = status;
        this.assignedAt = assignedAt;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public Long getRiderId() {
        return riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
}
