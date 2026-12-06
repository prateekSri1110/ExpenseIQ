package com.expense.ExpenseIQ.Config;

import com.expense.ExpenseIQ.Service.CustomUserDetailsService;
import com.expense.ExpenseIQ.Service.JwtService;
import com.expense.ExpenseIQ.Service.JwtRevocationService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final JwtRevocationService jwtRevocationService;
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/api/auth/register") || path.equals("/api/auth/login");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);
        try {
            String subject = jwtService.extractSubject(token);
            String tokenId = jwtService.extractTokenId(token);
            if (subject == null || subject.isBlank() || tokenId == null || tokenId.isBlank()) {
                authenticationEntryPoint.commence(request, response, new BadCredentialsException("Invalid JWT subject."));
                return;
            }
            if (jwtRevocationService.isRevoked(tokenId)) {
                authenticationEntryPoint.commence(request, response, new BadCredentialsException("JWT has been revoked."));
                return;
            }
            UserDetails userDetails = userDetailsService.loadUserByUsername(subject);
            if (!jwtService.isTokenValid(token, userDetails)) {
                authenticationEntryPoint.commence(request, response, new BadCredentialsException("Invalid token."));
                return;
            }
            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(
                            userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (JwtException | IllegalArgumentException exception) {
            authenticationEntryPoint.commence(request, response,
                    new BadCredentialsException("Invalid or expired token.", exception));
            return;
        } catch (UsernameNotFoundException exception) {
            authenticationEntryPoint.commence(request, response,
                    new BadCredentialsException("Invalid token subject.", exception));
            return;
        }
        filterChain.doFilter(request, response);
    }
}
