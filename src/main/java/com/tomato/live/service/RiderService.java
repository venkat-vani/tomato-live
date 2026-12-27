package com.tomato.live.service;

import com.tomato.live.dto.RiderRequest;
import com.tomato.live.dto.RiderResponse;
import com.tomato.live.entity.Rider;
import com.tomato.live.entity.RiderStatus;
import com.tomato.live.repository.RiderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RiderService {

    private final RiderRepository riderRepository;

    public RiderService(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    @Transactional
    public RiderResponse createRider(RiderRequest request) {

        if (riderRepository.existsByPhone(request.getPhone())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number already exists"
            );
        }

        if (request.getEmail() != null
                && !request.getEmail().isBlank()
                && riderRepository.existsByEmail(request.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        Rider rider = new Rider();

        rider.setName(request.getName());
        rider.setPhone(request.getPhone());
        rider.setEmail(request.getEmail());
        rider.setStatus(RiderStatus.AVAILABLE);

        Rider savedRider = riderRepository.save(rider);

        return convertToResponse(savedRider);
    }

    @Transactional(readOnly = true)
    public List<RiderResponse> getAllRiders() {

        return riderRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RiderResponse getRiderById(Long id) {

        Rider rider = riderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider not found"
                ));

        return convertToResponse(rider);
    }

    @Transactional
    public RiderResponse updateRiderStatus(
            Long id,
            RiderStatus status) {

        Rider rider = riderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rider not found"
                ));

        if (status == RiderStatus.AVAILABLE
                && rider.getCurrentOrderCount() > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rider cannot be AVAILABLE while active orders exist"
            );
        }

        rider.setStatus(status);

        return convertToResponse(riderRepository.save(rider));
    }

    private RiderResponse convertToResponse(Rider rider) {

        RiderResponse response = new RiderResponse();

        response.setId(rider.getId());
        response.setName(rider.getName());
        response.setPhone(rider.getPhone());
        response.setEmail(rider.getEmail());
        response.setStatus(rider.getStatus());
        response.setMaxCapacity(rider.getMaxCapacity());
        response.setCurrentOrderCount(rider.getCurrentOrderCount());
        response.setRemainingCapacity(rider.getAvailableCapacity());
        response.setCreatedAt(rider.getCreatedAt());

        return response;
    }
}