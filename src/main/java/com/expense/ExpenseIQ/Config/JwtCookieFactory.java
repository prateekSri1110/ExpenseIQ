package com.expense.ExpenseIQ.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class JwtCookieFactory {

    public static final String COOKIE_NAME = "ACCESS_TOKEN";

    private final boolean secure;
    private final String sameSite;
    private final String path;

    public JwtCookieFactory(
            @Value("${app.auth.cookie-secure:false}") boolean secure,
            @Value("${app.auth.cookie-same-site:Lax}") String sameSite,
            @Value("${server.servlet.context-path:/}") String contextPath) {
        this.secure = secure;
        this.sameSite = sameSite;
        this.path = contextPath.endsWith("/") && contextPath.length() > 1
                ? contextPath.substring(0, contextPath.length() - 1)
                : contextPath;
    }

    public ResponseCookie create(String token, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, token)
                .httpOnly(true)
                .secure(secure)
                .path(path)
                .sameSite(sameSite)
                .maxAge(maxAge)
                .build();
    }

    public ResponseCookie clear() {
        return ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(secure)
                .path(path)
                .sameSite(sameSite)
                .maxAge(Duration.ZERO)
                .build();
    }
}
