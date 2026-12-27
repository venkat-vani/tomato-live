
package com.tomato.live.controller;

import com.tomato.live.dto.DispatchRequest;
import com.tomato.live.service.DispatchQueueService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final DispatchQueueService dispatchQueueService;

    public DispatchController(
            DispatchQueueService dispatchQueueService) {

        this.dispatchQueueService = dispatchQueueService;
    }

    @PostMapping("/queue")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> enqueueDispatch(
            @Valid @RequestBody DispatchRequest request) {

        dispatchQueueService.enqueue(request);

        return Map.of(
                "message", "Order added to dispatch queue",
                "orderCode", request.getOrderCode(),
                "status", "QUEUED"
        );
    }
}
