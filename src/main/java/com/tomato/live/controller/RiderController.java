
package com.tomato.live.controller;

import com.tomato.live.dto.RiderRequest;
import com.tomato.live.dto.RiderResponse;
import com.tomato.live.dto.UpdateRiderStatusRequest;
import com.tomato.live.dto.RiderLocationRequest;
import com.tomato.live.entity.RiderLocation;
import com.tomato.live.service.RiderService;
import com.tomato.live.service.RiderLocationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riders")
public class RiderController {

    private final RiderService riderService;
    private final RiderLocationService riderLocationService;

    // Constructor injection
    public RiderController(
            RiderService riderService,
            RiderLocationService riderLocationService) {

        this.riderService = riderService;
        this.riderLocationService = riderLocationService;
    }

    // Create a new rider
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RiderResponse createRider(
            @Valid @RequestBody RiderRequest request) {

        return riderService.createRider(request);
    }

    // Get all riders
    @GetMapping
    public List<RiderResponse> getAllRiders() {

        return riderService.getAllRiders();
    }

    // Get rider by ID
    @GetMapping("/{id}")
    public RiderResponse getRiderById(
            @PathVariable Long id) {

        return riderService.getRiderById(id);
    }

    // Update rider status
    @PatchMapping("/{id}/status")
    public RiderResponse updateRiderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRiderStatusRequest request) {

        return riderService.updateRiderStatus(
                id,
                request.getStatus()
        );
    }

    // Update rider GPS location
    @PutMapping("/{riderId}/location")
    public RiderLocation updateRiderLocation(
            @PathVariable Long riderId,
            @Valid @RequestBody RiderLocationRequest request) {

        return riderLocationService.updateLocation(
                riderId,
                request.getLatitude(),
                request.getLongitude()
        );
    }
}
