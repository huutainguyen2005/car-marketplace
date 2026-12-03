package com.carmarketplace.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class JwtConfig {

    @Value("${app.clerk.issuer-uri:}")
    private String issuerUri;

    @Value("${app.clerk.jwks-url:}")
    private String jwksUrl;

    @Value("${app.clerk.audience:}")
    private String audience;

    @Value("${app.clerk.authorized-parties:}")
    private String authorizedParties;

    @Bean
    @ConditionalOnMissingBean(JwtDecoder.class)
    public JwtDecoder jwtDecoder() {
        if (!StringUtils.hasText(jwksUrl) && !StringUtils.hasText(issuerUri)) {
            return token -> {
                throw new BadCredentialsException("Clerk JWT verification is not configured");
            };
        }

        String resolvedJwksUrl = StringUtils.hasText(jwksUrl)
                ? jwksUrl.trim()
                : issuerUri.trim().replaceAll("/+$", "") + "/.well-known/jwks.json";

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(resolvedJwksUrl).build();
        decoder.setJwtValidator(buildValidator());
        return decoder;
    }

    public OAuth2TokenValidator<Jwt> buildValidator() {
        List<OAuth2TokenValidator<Jwt>> validators = new ArrayList<>();
        validators.add(new JwtTimestampValidator());

        if (StringUtils.hasText(issuerUri)) {
            validators.add(new JwtIssuerValidator(issuerUri.trim()));
        }

        if (StringUtils.hasText(audience)) {
            String expectedAudience = audience.trim();
            validators.add(jwt -> {
                List<String> tokenAudience = jwt.getAudience();
                if (tokenAudience != null && tokenAudience.contains(expectedAudience)) {
                    return OAuth2TokenValidatorResult.success();
                }
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Token audience is invalid", null));
            });
        }

        if (StringUtils.hasText(authorizedParties)) {
            Set<String> allowedParties = Arrays.stream(authorizedParties.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
            if (!allowedParties.isEmpty()) {
                validators.add(jwt -> {
                    String azp = jwt.getClaimAsString("azp");
                    if (azp == null || allowedParties.contains(azp)) {
                        return OAuth2TokenValidatorResult.success();
                    }
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "Authorized party (azp) is not allowed", null));
                });
            }
        }

        return new DelegatingOAuth2TokenValidator<>(validators);
    }
}

