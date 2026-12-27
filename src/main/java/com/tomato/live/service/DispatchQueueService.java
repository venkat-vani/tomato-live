
package com.tomato.live.service;

import com.tomato.live.dto.DispatchRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class DispatchQueueService {

    private static final String QUEUE = "dispatch:queue";

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public DispatchQueueService(
            StringRedisTemplate redisTemplate,
            JsonMapper jsonMapper) {

        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void enqueue(DispatchRequest request) {
        try {
            String payload =
                    jsonMapper.writeValueAsString(request);

            redisTemplate.opsForList()
                    .rightPush(QUEUE, payload);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to enqueue dispatch request", e);
        }
    }
}
