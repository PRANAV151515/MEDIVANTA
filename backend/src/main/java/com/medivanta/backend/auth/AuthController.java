package com.medivanta.backend.auth;

import com.medivanta.backend.security.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RateLimiter rateLimiter;

    @Value("${app.ratelimit.login-ip-per-minute}")
    private int loginIpPerMinute;

    @Value("${app.ratelimit.login-failures-per-email}")
    private int loginFailuresPerEmail;

    @Value("${app.ratelimit.login-lock-minutes}")
    private int loginLockMinutes;

    @Value("${app.ratelimit.register-ip-per-hour}")
    private int registerIpPerHour;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(HttpServletRequest http,
                                 @Valid @RequestBody RegisterRequest request) {
        String ipKey = "register:ip:" + http.getRemoteAddr();

        if (!rateLimiter.tryAcquire(ipKey, registerIpPerHour, Duration.ofHours(1))) {
            throw tooManyRequests();
        }

        return UserResponse.from(authService.register(request));
    }

    @PostMapping("/login")
    public LoginResponse login(HttpServletRequest http,
                               @Valid @RequestBody LoginRequest request) {
        String ipKey = "login:ip:" + http.getRemoteAddr();
        String failKey = "login:fail:" + request.email().trim().toLowerCase();
        Duration lockWindow = Duration.ofMinutes(loginLockMinutes);

        if (!rateLimiter.tryAcquire(ipKey, loginIpPerMinute, Duration.ofMinutes(1))) {
            throw tooManyRequests();
        }

        if (rateLimiter.isLimited(failKey, loginFailuresPerEmail, lockWindow)) {
            throw tooManyRequests();
        }

        try {
            LoginResponse response = authService.login(request);
            rateLimiter.clear(failKey);
            return response;
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().value() == 401) {
                rateLimiter.record(failKey);
            }
            throw e;
        }
    }

    private ResponseStatusException tooManyRequests() {
        return new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Too many requests. Please try again later.");
    }
}