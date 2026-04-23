package com.fooddelivery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    // Injected via constructor to avoid circular dependency
    private final JwtRequestFilter jwtRequestFilter;

    public SecurityConfig(JwtRequestFilter jwtRequestFilter) {
        this.jwtRequestFilter = jwtRequestFilter;
    }

    // ── BCrypt Password Encoder ───────────────────────────────────────
    // Used when:
    // 1. Registering user — hash the password before saving to DB
    // 2. Login — Spring uses this to compare typed password with DB hash
    // BCrypt is one-way — cannot decrypt, only compare
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ── DaoAuthenticationProvider ─────────────────────────────────────
    // Does two things:
    // 1. Loads user from DB via UserDetailsService (loadUserByUsername)
    // 2. Compares passwords using PasswordEncoder (BCrypt.matches)
    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── AuthenticationManager ─────────────────────────────────────────
    // The main entry point for authentication
    // AuthService calls: authManager.authenticate(email, password)
    // AuthManager delegates to DaoAuthenticationProvider
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── Security Filter Chain ─────────────────────────────────────────
    // Defines which URLs are public and which require authentication
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            // ── Disable CSRF ──────────────────────────────────────────
            // CSRF protection is for session-based apps
            // We use JWT (stateless) → CSRF not needed
            .csrf(csrf -> csrf.disable())

            // ── Custom 401 response ───────────────────────────────────
            // When unauthenticated user hits protected endpoint
            // Return JSON 401 instead of redirect to login page
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, e) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.getWriter()
                        .write("{\"error\":\"Unauthorized — please login\"}");
                })
            )

            // ── URL Authorization Rules ───────────────────────────────
            // Rules evaluated TOP TO BOTTOM — first match wins
            .authorizeHttpRequests(auth -> auth

                // Public — no JWT needed
                .requestMatchers(
                    "/", "/index.html", "/register.html",
                    "/customer.html", "/restaurant.html",
                    "/delivery.html", "/admin.html",
                    "/js/**", "/css/**"
                ).permitAll()

                // Auth endpoints — must be public (that's how you get a token)
                .requestMatchers("/api/auth/**").permitAll()

                // WebSocket endpoint — must allow connection before auth
                .requestMatchers("/ws/**").permitAll()
                
                // Customer APIs
                .requestMatchers("/api/customer/**")
                    .hasRole("CUSTOMER")
                // hasRole("CUSTOMER") → checks for "ROLE_CUSTOMER" in JWT
                 // In authorizeHttpRequests — add this line
                    .requestMatchers("/api/payment/**").hasRole("CUSTOMER")

                // Restaurant owner APIs
                .requestMatchers("/api/restaurant/**")
                    .hasRole("RESTAURANT_OWNER")

                // Delivery partner APIs
                .requestMatchers("/api/delivery/**")
                    .hasRole("DELIVERY_PARTNER")

                // Admin APIs
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // Everything else needs any valid JWT
                .anyRequest().authenticated()
            )

            // ── Stateless sessions ────────────────────────────────────
            // No server-side sessions — JWT carries all auth info
            // Each request is independent — no HttpSession created
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );

        // ── Add JWT filter ────────────────────────────────────────────
        // Run JwtRequestFilter BEFORE Spring's default auth filter
        // This way JWT is validated before Spring tries to redirect to login
        http.addFilterBefore(jwtRequestFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}