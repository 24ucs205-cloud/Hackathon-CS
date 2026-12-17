
package com.hackathon.backend.config;

import com.hackathon.backend.security.CustomUserDetailsService;
import com.hackathon.backend.security.JwtAuthFilter;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    // ==========================================
    // PASSWORD ENCODER
    // ==========================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // AUTHENTICATION PROVIDER
    // ==========================================

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    // ==========================================
    // AUTHENTICATION MANAGER
    // ==========================================

    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration config
    ) throws Exception {

        return config.getAuthenticationManager();
    }

    // ==========================================
    // CORS
    // ==========================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
            new CorsConfiguration();

        List<String> origins = Arrays.stream(
                allowedOrigins.split(",")
            )
            .map(String::trim)
            .filter(origin -> !origin.isEmpty())
            .toList();

        configuration.setAllowedOriginPatterns(origins);

        configuration.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
        );

        configuration.setAllowedHeaders(
            List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            configuration
        );

        return source;
    }

    // ==========================================
    // SECURITY FILTER CHAIN
    // ==========================================

    @Bean
    public SecurityFilterChain filterChain(
        HttpSecurity http
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors ->
                cors.configurationSource(
                    corsConfigurationSource()
                )
            )

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/api/auth/login",
                    "/api/auth/register"
                ).permitAll()

                .requestMatchers(
                    "/ws/**"
                ).permitAll()

                .requestMatchers(
                    "/api/certificates/verify/**"
                ).permitAll()

                .requestMatchers(
                    "/actuator/health"
                ).permitAll()

                .requestMatchers(
                    "/api/home/**"
                ).permitAll()

                .requestMatchers(
                    "/"
                ).permitAll()

                .requestMatchers(
                    "/api/admin/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/api/judge/**"
                ).hasAnyRole("JUDGE", "ADMIN")

                .requestMatchers(
                    "/api/questions/generate"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/api/questions"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.DELETE,
                    "/api/proctoring/alerts"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/api/proctoring/alerts/**"
                ).hasAnyRole("ADMIN", "JUDGE")

                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/api/proctoring/events"
                ).hasRole("PARTICIPANT")

                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/api/certificates"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/api/certificates"
                ).hasAnyRole("ADMIN", "JUDGE")

                .requestMatchers(
                    "/api/plagiarism/**"
                ).hasAnyRole("ADMIN", "JUDGE")

                .requestMatchers(
                    "/api/analytics/**"
                ).hasAnyRole("ADMIN", "JUDGE")

                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/api/evaluations/**"
                ).hasAnyRole("ADMIN", "JUDGE")

                .requestMatchers(
                    org.springframework.http.HttpMethod.GET,
                    "/api/evaluations"
                ).hasAnyRole("ADMIN", "JUDGE")

                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/api/teams/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.PUT,
                    "/api/teams/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    org.springframework.http.HttpMethod.DELETE,
                    "/api/teams/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/api/competition/start-round-i",
                    "/api/competition/start-round-ii",
                    "/api/competition/stop-round-i",
                    "/api/competition/stop-round-ii"
                ).hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .authenticationProvider(
                authenticationProvider()
            )

            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
