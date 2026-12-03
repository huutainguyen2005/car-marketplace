package com.carmarketplace.security;

import com.carmarketplace.user.entity.User;
import com.carmarketplace.user.entity.UserRole;
import com.carmarketplace.user.entity.UserStatus;
import com.carmarketplace.user.repository.UserRepository;
import com.carmarketplace.user.service.UserProvisioningService;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndUserIntegrationTest {

    private static final KeyPair KEY_PAIR = generateKeyPair();
    private static final KeyPair OTHER_KEY_PAIR = generateKeyPair();

    @TestConfiguration
    static class TestJwtConfig {
        @Bean
        @Primary
        JwtDecoder testJwtDecoder(JwtConfig jwtConfig) {
            NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) KEY_PAIR.getPublic()).build();
            decoder.setJwtValidator(jwtConfig.buildValidator());
            return decoder;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProvisioningService userProvisioningService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void validJwtProvisionsUserAndReturnsProfile() throws Exception {
        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_clerk_001",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.clerkUserId").doesNotExist());

        User saved = userRepository.findByClerkUserId("user_clerk_001").orElseThrow();
        assertThat(saved.getRole()).isEqualTo(UserRole.USER);
        assertThat(saved.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void invalidSignatureJwtIsRejected() throws Exception {
        String token = signToken(
                (RSAPrivateKey) OTHER_KEY_PAIR.getPrivate(),
                "user_clerk_002",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void expiredJwtIsRejected() throws Exception {
        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_clerk_003",
                "https://test-clerk.example.com",
                Instant.now().minusSeconds(120)
        );

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidIssuerJwtIsRejected() throws Exception {
        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_clerk_004",
                "https://evil-issuer.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedAccessIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userRoleCannotAccessAdminEndpoint() throws Exception {
        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_regular_01",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/admin/status")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminRoleCanAccessAdminEndpoint() throws Exception {
        userRepository.save(User.builder()
                .clerkUserId("user_admin_01")
                .email("admin@example.com")
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .build());

        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_admin_01",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/admin/status")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

    @Test
    void suspendedUserIsBlockedFromProtectedEndpoints() throws Exception {
        userRepository.save(User.builder()
                .clerkUserId("user_suspended_01")
                .role(UserRole.USER)
                .status(UserStatus.SUSPENDED)
                .build());

        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_suspended_01",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Account is suspended"));
    }

    @Test
    void deletedUserIsBlockedFromProtectedEndpoints() throws Exception {
        userRepository.save(User.builder()
                .clerkUserId("user_deleted_01")
                .role(UserRole.USER)
                .status(UserStatus.DELETED)
                .build());

        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_deleted_01",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Account is deleted"));
    }

    @Test
    void updateProfileUpdatesAllowedFieldsAndPreventsRoleEscalation() throws Exception {
        String token = signToken(
                (RSAPrivateKey) KEY_PAIR.getPrivate(),
                "user_profile_01",
                "https://test-clerk.example.com",
                Instant.now().plusSeconds(300)
        );

        String body = """
                {
                  "fullName": "Nguyen Van A",
                  "phone": "0909123456",
                  "location": "Ho Chi Minh City",
                  "bio": "Car enthusiast",
                  "role": "ADMIN",
                  "status": "SUSPENDED"
                }
                """;

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.data.phone").value("0909123456"))
                .andExpect(jsonPath("$.data.location").value("Ho Chi Minh City"))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void concurrentProvisioningCreatesOnlyOneUser() throws Exception {
        int threads = 4;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Callable<User>> tasks = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            tasks.add(() -> userProvisioningService.findOrProvision("user_concurrent_01"));
        }

        List<Future<User>> results = executor.invokeAll(tasks);
        executor.shutdown();

        for (Future<User> future : results) {
            assertThat(future.get().getClerkUserId()).isEqualTo("user_concurrent_01");
        }
        assertThat(userRepository.findAll()).hasSize(1);
    }

    private static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String signToken(RSAPrivateKey privateKey, String subject, String issuer, Instant expiresAt)
            throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(subject)
                .issuer(issuer)
                .audience("car-marketplace-api")
                .claim("azp", "http://localhost:5173")
                .issueTime(Date.from(Instant.now().minusSeconds(10)))
                .notBeforeTime(Date.from(Instant.now().minusSeconds(10)))
                .expirationTime(Date.from(expiresAt))
                .build();

        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).type(JOSEObjectType.JWT).build(),
                claims
        );
        jwt.sign(new RSASSASigner(privateKey));
        return jwt.serialize();
    }
}

