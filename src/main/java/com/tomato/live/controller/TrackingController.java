
package com.tomato.live.controller;

import com.tomato.live.dto.TrackingResponse;
import com.tomato.live.service.TrackingService;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{orderCode}")
    public ResponseEntity<TrackingResponse> trackOrder(

            @PathVariable String orderCode,

            @RequestParam
            @DecimalMin("-90.0")
            @DecimalMax("90.0")
            Double destinationLatitude,

            @RequestParam
            @DecimalMin("-180.0")
            @DecimalMax("180.0")
            Double destinationLongitude
    ) {

        TrackingResponse response =
                trackingService.trackOrder(
                        orderCode,
                        destinationLatitude,
                        destinationLongitude
                );

        return ResponseEntity.ok(response);
    }
}
