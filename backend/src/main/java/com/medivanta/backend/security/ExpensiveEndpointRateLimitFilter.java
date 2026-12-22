package com.medivanta.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

public class ExpensiveEndpointRateLimitFilter extends OncePerRequestFilter {

    private static final AntPathMatcher MATCHER = new AntPathMatcher();

    private final RateLimiter rateLimiter;
    private final int predictionsPerMinute;
    private final int uploadsPerHour;

    public ExpensiveEndpointRateLimitFilter(RateLimiter rateLimiter,
                                            int predictionsPerMinute,
                                            int uploadsPerHour) {
        this.rateLimiter = rateLimiter;
        this.predictionsPerMinute = predictionsPerMinute;
        this.uploadsPerHour = uploadsPerHour;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        boolean loggedIn = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        if (loggedIn && "POST".equals(request.getMethod())) {
            String path = request.getRequestURI();
            String user = authentication.getName();

            if (MATCHER.match("/api/patients/*/predictions/**", path)) {
                if (!rateLimiter.tryAcquire("predict:user:" + user, predictionsPerMinute, Duration.ofMinutes(1))) {
                    reject(response, 60);
                    return;
                }
            } else if (MATCHER.match("/api/patients/*/reports", path)) {
                if (!rateLimiter.tryAcquire("upload:user:" + user, uploadsPerHour, Duration.ofHours(1))) {
                    reject(response, 3600);
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, int windowSeconds) throws IOException {
        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(windowSeconds));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"Too many requests. Please try again later.\"}");
    }
}
