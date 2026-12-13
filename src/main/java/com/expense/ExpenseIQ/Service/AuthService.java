package com.expense.ExpenseIQ.Service;

import com.expense.ExpenseIQ.Dtos.AuthSession;
import com.expense.ExpenseIQ.Dtos.LoginRequest;
import com.expense.ExpenseIQ.Dtos.RegisterRequest;
import com.expense.ExpenseIQ.Dtos.UserProfileResponse;
import com.expense.ExpenseIQ.Dtos.UserResponse;
import com.expense.ExpenseIQ.Entity.AppUser;
import com.expense.ExpenseIQ.Repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtRevocationService jwtRevocationService;

    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (appUserRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must not exceed 72 UTF-8 bytes.");
        }
        try {
            AppUser user = appUserRepository.saveAndFlush(
                    new AppUser(email, request.name().trim(), request.phoneNumber().trim(),
                            passwordEncoder.encode(request.password())));
            return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getPhoneNumber());
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyRegisteredException();
        }
    }

    public AuthSession login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        normalizeEmail(request.email()), request.password()));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        AppUser user = appUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists."));
        String token = jwtService.generateToken(userDetails, user.getName());
        jwtRevocationService.register(token);
        return new AuthSession(token, jwtService.extractCsrfToken(token), jwtService.getExpirationSeconds());
    }

    public UserProfileResponse getUserDetails(String token) {
        String email = jwtService.extractEmail(token);
        String name = jwtService.extractName(token);
        if (email == null || email.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("The JWT does not contain user profile details. Please log in again.");
        }
        return new UserProfileResponse(email, name, jwtService.extractCsrfToken(token));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
