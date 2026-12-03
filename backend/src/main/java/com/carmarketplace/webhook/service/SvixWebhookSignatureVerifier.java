package com.carmarketplace.webhook.service;

import com.svix.Webhook;
import com.svix.exceptions.WebhookVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.http.HttpHeaders;
import java.util.List;
import java.util.Map;

@Component
public class SvixWebhookSignatureVerifier implements WebhookSignatureVerifier {

    private final String signingSecret;

    public SvixWebhookSignatureVerifier(
            @Value("${app.clerk.webhook-signing-secret:}") String signingSecret
    ) {
        this.signingSecret = signingSecret;
    }

    @Override
    public void verify(String payload, String svixId, String svixTimestamp, String svixSignature) {
        if (!StringUtils.hasText(signingSecret)) {
            throw new BadCredentialsException("Webhook signing secret is not configured");
        }
        if (!StringUtils.hasText(svixId) || !StringUtils.hasText(svixTimestamp) || !StringUtils.hasText(svixSignature)) {
            throw new BadCredentialsException("Missing required Svix webhook headers");
        }

        try {
            Webhook webhook = new Webhook(signingSecret);
            HttpHeaders headers = HttpHeaders.of(
                    Map.of(
                            "svix-id", List.of(svixId),
                            "svix-timestamp", List.of(svixTimestamp),
                            "svix-signature", List.of(svixSignature)
                    ),
                    (k, v) -> true
            );
            webhook.verify(payload, headers);
        } catch (WebhookVerificationException ex) {
            throw new BadCredentialsException("Invalid webhook signature", ex);
        }
    }
}

