package com.carmarketplace.webhook.controller;

import com.carmarketplace.common.response.ApiResponse;
import com.carmarketplace.webhook.service.ClerkWebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/webhooks/clerk")
@RequiredArgsConstructor
public class ClerkWebhookController {

    private final ClerkWebhookService clerkWebhookService;

    @PostMapping
    public ApiResponse<Void> handleClerkWebhook(
            @RequestBody String rawPayload,
            @RequestHeader(value = "svix-id", required = false) String svixId,
            @RequestHeader(value = "svix-timestamp", required = false) String svixTimestamp,
            @RequestHeader(value = "svix-signature", required = false) String svixSignature
    ) {
        clerkWebhookService.processWebhook(rawPayload, svixId, svixTimestamp, svixSignature);
        return ApiResponse.ok("Webhook processed successfully");
    }
}

