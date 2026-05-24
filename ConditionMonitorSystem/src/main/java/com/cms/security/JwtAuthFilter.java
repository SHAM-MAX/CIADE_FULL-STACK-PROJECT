package com.cms.security;

import com.cms.model.User;
import com.cms.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtUtil jwtUtil;
    private final AuthenticationEntryPoint authenticationEntryPoint;
    private final UserRepository userRepository;

    public JwtAuthFilter(
            JwtUtil jwtUtil,
            AuthenticationEntryPoint authenticationEntryPoint,
            UserRepository userRepository
    ) {
        this.jwtUtil = jwtUtil;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith(SecurityConstants.BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(SecurityConstants.BEARER_PREFIX.length());
            Claims claims = jwtUtil.extractAllClaims(token);
            String username = claims.getSubject();

            if (username == null || username.isBlank()) {
                throw new BadCredentialsException("JWT subject is missing");
            }

            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new BadCredentialsException("JWT subject is unknown"));
            Number tokenPasswordChangedAt = claims.get("passwordChangedAt", Number.class);
            if (user.getPasswordChangedAt() != null && tokenPasswordChangedAt != null) {
                long currentPasswordChangedAt = user.getPasswordChangedAt().toInstant(ZoneOffset.UTC).toEpochMilli();
                if (tokenPasswordChangedAt.longValue() < currentPasswordChangedAt) {
                    throw new BadCredentialsException("JWT was issued before password change");
                }
            }

            @SuppressWarnings("unchecked")
            List<String> roles = claims.get(SecurityConstants.JWT_ROLES_CLAIM, List.class);
            if (roles == null || roles.isEmpty()) {
                throw new BadCredentialsException("JWT roles claim is missing");
            }

            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(AppRole::fromName)
                    .map(AppRole::authority)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("JWT authentication established username={} authorities={}", username, authorities);
            filterChain.doFilter(request, response);
        } catch (JwtException | IllegalArgumentException | AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            log.warn("JWT authentication rejected path={} reason={}", request.getRequestURI(), ex.getClass().getSimpleName());
            authenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException("Invalid JWT", ex)
            );
        }
    }
}
