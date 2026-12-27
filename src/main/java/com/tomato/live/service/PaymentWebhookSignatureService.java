
package com.tomato.live.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class PaymentWebhookSignatureService {

    private static final String HMAC_SHA256 = "HmacSHA256";

    private final String webhookSecret;

    public PaymentWebhookSignatureService(
            @Value("${app.payment.webhook-secret}") String webhookSecret
    ) {
        this.webhookSecret = webhookSecret;
    }

    public boolean isValidSignature(String payload, String receivedSignature) {

        if (payload == null || receivedSignature == null
                || receivedSignature.isBlank()) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    HMAC_SHA256
            );

            mac.init(secretKey);

            byte[] calculatedHash = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            String calculatedSignature =
                    HexFormat.of().formatHex(calculatedHash);

            return MessageDigest.isEqual(
                    calculatedSignature.getBytes(StandardCharsets.US_ASCII),
                    receivedSignature.trim().toLowerCase()
                            .getBytes(StandardCharsets.US_ASCII)
            );

        } catch (Exception exception) {
            return false;
        }
    }
}
