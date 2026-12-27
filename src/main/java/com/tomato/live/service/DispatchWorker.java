
package com.tomato.live.service;

import com.tomato.live.dto.DispatchRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DispatchWorker {

    private static final String QUEUE = "dispatch:queue";
    private static final String FAILED_QUEUE = "dispatch:failed";

    private static final int BATCH_SIZE = 25;

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;
    private final DispatchService dispatchService;

    public DispatchWorker(
            StringRedisTemplate redisTemplate,
            JsonMapper jsonMapper,
            DispatchService dispatchService) {

        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
        this.dispatchService = dispatchService;
    }

    @Scheduled(fixedDelay = 10)
    public void processQueue() {

        for (int i = 0; i < BATCH_SIZE; i++) {

            String payload =
                    redisTemplate.opsForList().leftPop(QUEUE);

            if (payload == null) {
                break;
            }

            try {
                DispatchRequest request =
                        jsonMapper.readValue(
                                payload,
                                DispatchRequest.class
                        );

                dispatchService.assignNearestRider(request);

                System.out.println(
                        "Dispatch successful: " + request.getOrderCode()
                );

            } catch (Exception e) {

                System.err.println(
                        "Dispatch failed: " + e.getMessage()
                );

                redisTemplate.opsForList()
                        .rightPush(FAILED_QUEUE, payload);
            }
        }
    }
}
