package com.expense.ExpenseIQ.Controller;

import com.expense.ExpenseIQ.Dtos.AuthResponse;
import com.expense.ExpenseIQ.Dtos.AuthSession;
import com.expense.ExpenseIQ.Dtos.ApiResponse;
import com.expense.ExpenseIQ.Dtos.LoginRequest;
import com.expense.ExpenseIQ.Dtos.RegisterRequest;
import com.expense.ExpenseIQ.Dtos.UserProfileResponse;
import com.expense.ExpenseIQ.Dtos.UserResponse;
import com.expense.ExpenseIQ.Config.JwtCookieFactory;
import com.expense.ExpenseIQ.Service.AuthService;
import com.expense.ExpenseIQ.Service.JwtRevocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtRevocationService jwtRevocationService;
    private final JwtCookieFactory jwtCookieFactory;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        HttpStatus status = HttpStatus.CREATED;
        return ResponseEntity.status(status)
                .body(ApiResponse.of(status, "User registered successfully.", authService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthSession session = authService.login(request);
        ResponseCookie cookie = jwtCookieFactory.create(
                session.accessToken(), java.time.Duration.ofSeconds(session.expiresIn()));
        HttpStatus status = HttpStatus.OK;
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.of(status, "Login successful.",
                        new AuthResponse("Bearer", session.expiresIn(), session.csrfToken())));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> currentUser(HttpServletRequest request) {
        HttpStatus status = HttpStatus.OK;
        return ResponseEntity.ok(ApiResponse.of(
                status, "User details retrieved successfully.",
                authService.getUserDetails(tokenFromRequest(request))));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        String token = tokenFromRequest(request);
        jwtRevocationService.revoke(token);
        HttpStatus status = HttpStatus.OK;
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtCookieFactory.clear().toString())
                .body(ApiResponse.of(status, "Logout successful. Token has been revoked.", null));
    }

    private String tokenFromRequest(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")
                && authorization.length() > "Bearer ".length()) {
            return authorization.substring("Bearer ".length());
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (JwtCookieFactory.COOKIE_NAME.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                    return cookie.getValue();
                }
            }
        }
        throw new IllegalArgumentException("A valid Bearer token or access-token cookie is required.");
    }
}
