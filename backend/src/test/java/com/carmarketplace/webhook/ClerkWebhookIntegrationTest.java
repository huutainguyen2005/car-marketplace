package com.carmarketplace.webhook;

import com.carmarketplace.user.entity.User;
import com.carmarketplace.user.entity.UserRole;
import com.carmarketplace.user.entity.UserStatus;
import com.carmarketplace.user.repository.UserRepository;
import com.carmarketplace.webhook.repository.ClerkWebhookEventRepository;
import com.svix.Webhook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClerkWebhookIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClerkWebhookEventRepository webhookEventRepository;

    @Value("${app.clerk.webhook-signing-secret}")
    private String webhookSecret;

    @BeforeEach
    void setUp() {
        webhookEventRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void validWebhookCreatesUserAndIsIdempotent() throws Exception {
        String payload = """
                {
                  "type": "user.created",
                  "data": {
                    "id": "user_wh_001",
                    "first_name": "Minh",
                    "last_name": "Tran",
                    "image_url": "https://example.com/avatar.png",
                    "primary_email_address_id": "email_1",
                    "email_addresses": [
                      { "id": "email_1", "email_address": "minh@example.com" }
                    ]
                  }
                }
                """;

        String msgId = "msg_evt_001";
        long timestamp = Instant.now().getEpochSecond();
        String signature = new Webhook(webhookSecret).sign(msgId, timestamp, payload);

        mockMvc.perform(post("/api/v1/webhooks/clerk")
                        .header("svix-id", msgId)
                        .header("svix-timestamp", String.valueOf(timestamp))
                        .header("svix-signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        User created = userRepository.findByClerkUserId("user_wh_001").orElseThrow();
        assertThat(created.getEmail()).isEqualTo("minh@example.com");
        assertThat(created.getFullName()).isEqualTo("Minh Tran");
        assertThat(created.getAvatarUrl()).isEqualTo("https://example.com/avatar.png");
        assertThat(created.getRole()).isEqualTo(UserRole.USER);
        assertThat(created.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(webhookEventRepository.count()).isEqualTo(1);

        // Duplicate delivery with same svix-id must succeed idempotently
        mockMvc.perform(post("/api/v1/webhooks/clerk")
                        .header("svix-id", msgId)
                        .header("svix-timestamp", String.valueOf(timestamp))
                        .header("svix-signature", signature)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk());

        assertThat(userRepository.count()).isEqualTo(1);
        assertThat(webhookEventRepository.count()).isEqualTo(1);
    }

    @Test
    void invalidWebhookSignatureIsRejected() throws Exception {
        String payload = """
                { "type": "user.created", "data": { "id": "user_wh_bad" } }
                """;

        mockMvc.perform(post("/api/v1/webhooks/clerk")
                        .header("svix-id", "msg_bad_001")
                        .header("svix-timestamp", String.valueOf(Instant.now().getEpochSecond()))
                        .header("svix-signature", "v1,invalidsignature==")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        assertThat(userRepository.findByClerkUserId("user_wh_bad")).isEmpty();
    }

    @Test
    void userUpdatedPreservesAdminRoleAndUserDeletedMarksDeleted() throws Exception {
        userRepository.save(User.builder()
                .clerkUserId("user_wh_002")
                .email("old@example.com")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .build());

        String updatePayload = """
                {
                  "type": "user.updated",
                  "data": {
                    "id": "user_wh_002",
                    "first_name": "Lan",
                    "last_name": "Le",
                    "image_url": "https://example.com/new.png",
                    "primary_email_address_id": "email_2",
                    "email_addresses": [
                      { "id": "email_2", "email_address": "lan.new@example.com" }
                    ]
                  }
                }
                """;

        long ts = Instant.now().getEpochSecond();
        Webhook webhook = new Webhook(webhookSecret);
        mockMvc.perform(post("/api/v1/webhooks/clerk")
                        .header("svix-id", "msg_evt_upd_001")
                        .header("svix-timestamp", String.valueOf(ts))
                        .header("svix-signature", webhook.sign("msg_evt_upd_001", ts, updatePayload))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk());

        User updated = userRepository.findByClerkUserId("user_wh_002").orElseThrow();
        assertThat(updated.getEmail()).isEqualTo("lan.new@example.com");
        assertThat(updated.getFullName()).isEqualTo("Lan Le");
        assertThat(updated.getRole()).isEqualTo(UserRole.ADMIN);

        String deletePayload = """
                {
                  "type": "user.deleted",
                  "data": { "id": "user_wh_002" }
                }
                """;

        mockMvc.perform(post("/api/v1/webhooks/clerk")
                        .header("svix-id", "msg_evt_del_001")
                        .header("svix-timestamp", String.valueOf(ts))
                        .header("svix-signature", webhook.sign("msg_evt_del_001", ts, deletePayload))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deletePayload))
                .andExpect(status().isOk());

        User deleted = userRepository.findByClerkUserId("user_wh_002").orElseThrow();
        assertThat(deleted.getStatus()).isEqualTo(UserStatus.DELETED);
    }
}

