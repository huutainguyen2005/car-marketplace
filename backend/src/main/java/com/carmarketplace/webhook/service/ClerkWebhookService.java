package com.carmarketplace.webhook.service;

import com.carmarketplace.user.service.UserService;
import com.carmarketplace.webhook.entity.ClerkWebhookEvent;
import com.carmarketplace.webhook.repository.ClerkWebhookEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClerkWebhookService {

    private final WebhookSignatureVerifier signatureVerifier;
    private final ClerkWebhookEventRepository webhookEventRepository;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void processWebhook(String rawPayload, String svixId, String svixTimestamp, String svixSignature) {
        signatureVerifier.verify(rawPayload, svixId, svixTimestamp, svixSignature);

        if (webhookEventRepository.existsByClerkEventId(svixId)) {
            log.info("Skipping duplicate Clerk webhook event: {}", svixId);
            return;
        }

        JsonNode root = parsePayload(rawPayload);
        String eventType = root.path("type").asText("");
        JsonNode data = root.path("data");

        switch (eventType) {
            case "user.created", "user.updated" -> handleUserUpsert(data);
            case "user.deleted" -> handleUserDeleted(data);
            default -> log.debug("Ignoring unsupported Clerk webhook event type: {}", eventType);
        }

        try {
            webhookEventRepository.saveAndFlush(ClerkWebhookEvent.builder()
                    .clerkEventId(svixId)
                    .eventType(eventType)
                    .build());
        } catch (DataIntegrityViolationException ex) {
            log.info("Concurrent duplicate Clerk webhook event detected: {}", svixId);
        }
    }

    private void handleUserUpsert(JsonNode data) {
        String clerkUserId = textOrNull(data, "id");
        if (!StringUtils.hasText(clerkUserId)) {
            throw new IllegalArgumentException("Webhook payload missing user id");
        }

        String email = extractPrimaryEmail(data);
        String fullName = extractFullName(data);
        String avatarUrl = textOrNull(data, "image_url");

        userService.syncFromClerkWebhook(clerkUserId, email, fullName, avatarUrl);
    }

    private void handleUserDeleted(JsonNode data) {
        String clerkUserId = textOrNull(data, "id");
        if (StringUtils.hasText(clerkUserId)) {
            userService.markDeletedByClerkUserId(clerkUserId);
        }
    }

    private JsonNode parsePayload(String rawPayload) {
        try {
            return objectMapper.readTree(rawPayload);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Invalid JSON webhook payload", ex);
        }
    }

    private String extractPrimaryEmail(JsonNode data) {
        String primaryEmailId = textOrNull(data, "primary_email_address_id");
        JsonNode emailAddresses = data.path("email_addresses");
        if (!emailAddresses.isArray()) {
            return null;
        }

        String fallbackEmail = null;
        for (JsonNode emailNode : emailAddresses) {
            String emailAddress = textOrNull(emailNode, "email_address");
            if (fallbackEmail == null && emailAddress != null) {
                fallbackEmail = emailAddress;
            }
            if (primaryEmailId != null && primaryEmailId.equals(textOrNull(emailNode, "id"))) {
                return emailAddress;
            }
        }
        return fallbackEmail;
    }

    private String extractFullName(JsonNode data) {
        String firstName = textOrNull(data, "first_name");
        String lastName = textOrNull(data, "last_name");
        if (StringUtils.hasText(firstName) && StringUtils.hasText(lastName)) {
            return firstName + " " + lastName;
        }
        if (StringUtils.hasText(firstName)) {
            return firstName;
        }
        if (StringUtils.hasText(lastName)) {
            return lastName;
        }
        return textOrNull(data, "username");
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        String text = value.asText().trim();
        return text.isEmpty() ? null : text;
    }
}

