
package com.tomato.live.dto;

import com.tomato.live.entity.RiderStatus;

import jakarta.validation.constraints.NotNull;

public class UpdateRiderStatusRequest {

    @NotNull(message = "Rider status is required")
    private RiderStatus status;

    public RiderStatus getStatus() {
        return status;
    }

    public void setStatus(RiderStatus status) {
        this.status = status;
    }
}
