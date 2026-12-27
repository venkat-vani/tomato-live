
package com.tomato.live.controller;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import com.tomato.live.dto.PaymentResponse;
import com.tomato.live.dto.PaymentWebhookRequest;
import com.tomato.live.exception.TrackingException;
import com.tomato.live.service.PaymentWebhookService;
import com.tomato.live.service.PaymentWebhookSignatureService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
public class PaymentWebhookController {

    private final PaymentWebhookService webhookService;
    private final PaymentWebhookSignatureService signatureService;
    private final JsonMapper jsonMapper;
    private final Validator validator;

    public PaymentWebhookController(
            PaymentWebhookService webhookService,
            PaymentWebhookSignatureService signatureService,
            JsonMapper jsonMapper,
            Validator validator
    ) {
        this.webhookService = webhookService;
        this.signatureService = signatureService;
        this.jsonMapper = jsonMapper;
        this.validator = validator;
    }

    @PostMapping("/webhook")
    public ResponseEntity<PaymentResponse> receiveWebhook(
            @RequestHeader(
                    value = "X-Payment-Signature",
                    required = false
            ) String signature,
            @RequestBody String rawPayload
    ) {

        if (!signatureService.isValidSignature(rawPayload, signature)) {
            throw new TrackingException(
                    "Invalid payment webhook signature",
                    HttpStatus.UNAUTHORIZED
            );
        }

        PaymentWebhookRequest request;

        try {
            request = jsonMapper.readValue(
                    rawPayload,
                    PaymentWebhookRequest.class
            );
        } catch (JacksonException exception) {
            throw new TrackingException(
                    "Invalid webhook JSON payload",
                    HttpStatus.BAD_REQUEST
            );
        }

        Set<ConstraintViolation<PaymentWebhookRequest>> violations =
                validator.validate(request);

        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));

            throw new TrackingException(
                    errors,
                    HttpStatus.BAD_REQUEST
            );
        }

        PaymentResponse response =
                webhookService.processWebhook(request);

        return ResponseEntity.ok(response);
    }
}
