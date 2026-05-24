package com.cms.config;

import com.cms.security.CustomAccessDeniedHandler;
import com.cms.security.JwtAuthFilter;
import com.cms.security.JwtAuthenticationEntryPoint;
import com.cms.security.SecurityConstants;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final List<String> allowedOrigins;

    public SecurityConfig(
            JwtAuthFilter jwtAuthFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint,
            CustomAccessDeniedHandler accessDeniedHandler,
            @Value("#{'${app.cors.allowed-origins:http://localhost:4200}'.split(',')}") List<String> allowedOrigins
    ) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.allowedOrigins = allowedOrigins.stream()
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toList();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health/**").permitAll()

                .requestMatchers(HttpMethod.GET, "/api/admin/dashboard/industry-benchmark")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .requestMatchers(HttpMethod.GET, "/api/admin/reports/predictions")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER
                    )
                .requestMatchers("/api/admin/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers("/api/audit/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers("/api/employees/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers(HttpMethod.POST, "/api/machines").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers(HttpMethod.PUT, "/api/machines/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers(HttpMethod.DELETE, "/api/machines/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers(HttpMethod.POST, "/api/predictions/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/reports/**").hasAnyRole(SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_ADMIN, SecurityConstants.ROLE_ENGINEER)

                .requestMatchers(HttpMethod.GET, "/api/machines/**")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .requestMatchers(HttpMethod.GET, "/api/dashboard/**")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .requestMatchers(HttpMethod.GET, "/api/user/**")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .requestMatchers(HttpMethod.PUT, "/api/user/**")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .requestMatchers(HttpMethod.GET, "/api/predictions/**")
                    .hasAnyRole(
                            SecurityConstants.ROLE_SUPER_ADMIN,
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .requestMatchers(HttpMethod.POST, "/api/sensor-data")
                    .hasAnyRole(
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR
                    )
                .requestMatchers(HttpMethod.POST, "/api/predict")
                    .hasAnyRole(
                            SecurityConstants.ROLE_ADMIN,
                            SecurityConstants.ROLE_ENGINEER,
                            SecurityConstants.ROLE_OPERATOR,
                            SecurityConstants.ROLE_CUSTOMER_USER
                    )
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
