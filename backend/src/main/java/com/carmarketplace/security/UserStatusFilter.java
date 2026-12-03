package com.carmarketplace.security;

import com.carmarketplace.user.entity.UserStatus;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class UserStatusFilter extends OncePerRequestFilter {

    private final RestSecurityExceptionHandler securityExceptionHandler;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            if (principal.status() == UserStatus.SUSPENDED) {
                securityExceptionHandler.writeError(response, HttpStatus.FORBIDDEN, "Account is suspended");
                return;
            }
            if (principal.status() == UserStatus.DELETED) {
                securityExceptionHandler.writeError(response, HttpStatus.FORBIDDEN, "Account is deleted");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}

