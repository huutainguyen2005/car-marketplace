package com.carmarketplace.security;

import com.carmarketplace.user.entity.User;
import com.carmarketplace.user.entity.UserStatus;
import com.carmarketplace.user.service.UserProvisioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserProvisioningService userProvisioningService;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String clerkUserId = jwt.getSubject();
        if (!StringUtils.hasText(clerkUserId)) {
            throw new BadCredentialsException("JWT subject (sub) is missing");
        }

        User user = userProvisioningService.findOrProvision(clerkUserId);
        UserPrincipal principal = new UserPrincipal(
                user.getId(),
                user.getClerkUserId(),
                user.getRole(),
                user.getStatus()
        );

        Collection<GrantedAuthority> authorities = user.getStatus() == UserStatus.ACTIVE
                ? List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                : List.of();

        return new UsernamePasswordAuthenticationToken(principal, jwt, authorities);
    }
}

