
package com.tomato.live.dto;

import java.time.LocalDateTime;

public class TrackingResponse {

    private String orderCode;
    private String orderStatus;
    private String deliveryProgress;

    private Long riderId;
    private String riderName;
    private String riderPhone;
    private String riderStatus;

    private Double riderLatitude;
    private Double riderLongitude;
    private Double distanceKm;
    private Long estimatedTimeMinutes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TrackingResponse(
            String orderCode,
            String orderStatus,
            String deliveryProgress,
            Long riderId,
            String riderName,
            String riderPhone,
            String riderStatus,
            Double riderLatitude,
            Double riderLongitude,
            Double distanceKm,
            Long estimatedTimeMinutes,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.orderCode = orderCode;
        this.orderStatus = orderStatus;
        this.deliveryProgress = deliveryProgress;
        this.riderId = riderId;
        this.riderName = riderName;
        this.riderPhone = riderPhone;
        this.riderStatus = riderStatus;
        this.riderLatitude = riderLatitude;
        this.riderLongitude = riderLongitude;
        this.distanceKm = distanceKm;
        this.estimatedTimeMinutes = estimatedTimeMinutes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getDeliveryProgress() {
        return deliveryProgress;
    }

    public Long getRiderId() {
        return riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public String getRiderPhone() {
        return riderPhone;
    }

    public String getRiderStatus() {
        return riderStatus;
    }

    public Double getRiderLatitude() {
        return riderLatitude;
    }

    public Double getRiderLongitude() {
        return riderLongitude;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public Long getEstimatedTimeMinutes() {
        return estimatedTimeMinutes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
