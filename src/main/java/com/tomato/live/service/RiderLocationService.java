
package com.tomato.live.service;

import com.tomato.live.entity.Rider;
import com.tomato.live.entity.RiderLocation;
import com.tomato.live.repository.RiderLocationRepository;
import com.tomato.live.repository.RiderRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class RiderLocationService {

    private final RiderLocationRepository locationRepository;
    private final RiderRepository riderRepository;
    private final StringRedisTemplate redisTemplate;

    public RiderLocationService(
            RiderLocationRepository locationRepository,
            RiderRepository riderRepository,
            StringRedisTemplate redisTemplate) {

        this.locationRepository = locationRepository;
        this.riderRepository = riderRepository;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public RiderLocation updateLocation(
            Long riderId,
            Double latitude,
            Double longitude) {

        // Check whether the rider exists
        riderRepository.findById(riderId)
                .orElseThrow(() ->
                        new RuntimeException("Rider not found"));

        // Get existing location or create a new one
        RiderLocation location = locationRepository
                .findByRiderId(riderId)
                .orElseGet(RiderLocation::new);

        location.setRiderId(riderId);
        location.setLatitude(latitude);
        location.setLongitude(longitude);

        // Save latest location in MySQL
        RiderLocation savedLocation =
                locationRepository.save(location);

        // Save latest location in Redis
        String redisKey = "rider:location:" + riderId;

        Map<String, String> coordinates = new HashMap<>();
        coordinates.put("latitude", latitude.toString());
        coordinates.put("longitude", longitude.toString());

        redisTemplate.opsForHash()
                .putAll(redisKey, coordinates);

        return savedLocation;
    }
}
