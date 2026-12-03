package com.carmarketplace.webhook.repository;

import com.carmarketplace.webhook.entity.ClerkWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClerkWebhookEventRepository extends JpaRepository<ClerkWebhookEvent, UUID> {
    boolean existsByClerkEventId(String clerkEventId);
}

