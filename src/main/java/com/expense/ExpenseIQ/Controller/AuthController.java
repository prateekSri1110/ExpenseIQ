package com.expense.ExpenseIQ.Controller;

import com.expense.ExpenseIQ.Dtos.AuthResponse;
import com.expense.ExpenseIQ.Dtos.ApiResponse;
import com.expense.ExpenseIQ.Dtos.LoginRequest;
import com.expense.ExpenseIQ.Dtos.RegisterRequest;
import com.expense.ExpenseIQ.Dtos.UserResponse;
import com.expense.ExpenseIQ.Service.AuthService;
import com.expense.ExpenseIQ.Service.JwtRevocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtRevocationService jwtRevocationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        HttpStatus status = HttpStatus.CREATED;
        return ResponseEntity.status(status)
                .body(ApiResponse.of(status, "User registered successfully.", authService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        HttpStatus status = HttpStatus.OK;
        return ResponseEntity.status(status)
                .body(ApiResponse.of(status, "Login successful.", authService.login(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        if (!authorization.startsWith("Bearer ") || authorization.length() == "Bearer ".length()) {
            throw new IllegalArgumentException("A valid Bearer token is required.");
        }
        String token = authorization.substring("Bearer ".length());
        jwtRevocationService.revoke(token);
        HttpStatus status = HttpStatus.OK;
        return ResponseEntity.ok(ApiResponse.of(status, "Logout successful. Token has been revoked.", null));
    }
}
