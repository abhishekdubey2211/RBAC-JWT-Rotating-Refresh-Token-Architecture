package com.sample.security;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.sample.security.hashing.BCryptHashingService;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final BCryptHashingService bCryptHashingService;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter ;
    
    @Value("${app.security.isProd}")
    private boolean isProd;

    @Value("${app.security.allowed-origins}")
    private List<String> allowedOrigins;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http

            // =========================
            // CORS Configuration
            // =========================
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // =========================
            // CSRF Protection
            // =========================
            // For pure stateless REST APIs with JWT:
            .csrf(csrf -> csrf.disable())

            // =========================
            // Session Management
            // =========================
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // =========================
            // Headers Security (VAPT)
            // =========================
            .headers(headers -> headers
                // Content Security Policy
                .contentSecurityPolicy(csp ->
                    csp.policyDirectives(
                        "default-src 'self'; " +
                        "script-src 'self'; " +
                        "object-src 'none'; " +
                        "frame-ancestors 'none';"
                    )
                )

                // HSTS (HTTPS only)
                .httpStrictTransportSecurity(hsts ->
                    hsts.includeSubDomains(true)
                        .maxAgeInSeconds(31536000)
                )

                // Clickjacking protection
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)

                // Referrer Policy
                .referrerPolicy(referrer ->
                    referrer.policy(
                        ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN
                    )
                )
            )
            .exceptionHandling(ex -> ex
            	    .authenticationEntryPoint(authenticationEntryPoint)
            	    .accessDeniedHandler(accessDeniedHandler)
            	)
            // =========================
            // Authorization Rules
            // =========================
            .authorizeHttpRequests(auth -> auth

                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()

                // Swagger (if used)
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()

                // Admin APIs
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Permission-based endpoints
                .requestMatchers(HttpMethod.POST, "/users/**").hasAuthority("user_create")
                .requestMatchers(HttpMethod.GET, "/users/**").hasAuthority("user_view")
                .requestMatchers(HttpMethod.PUT, "/users/**").hasAuthority("user_update")
                .requestMatchers(HttpMethod.DELETE, "/users/**").hasAuthority("user_delete")
                .anyRequest().authenticated()
            )

            // Disable default login page
            .formLogin(form -> form.disable())
            .httpBasic(Customizer.withDefaults())
            .addFilterBefore(jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class)
           ;
//            .exceptionHandling(ex -> ex
//                .authenticationEntryPoint((req, res, ex1) ->
//                        res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
//                .accessDeniedHandler((req, res, ex1) ->
//                        res.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden"))
//            );

        return http.build();
    }

    // =========================
    // Authentication Provider
    // =========================
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
//        provider.setHideUserNotFoundExceptions(true); // Prevent user enumeration
        provider.setHideUserNotFoundExceptions(false); // 👈 THIS LINE

        return provider;
    }

    // =========================
    // Password Encoder
    // =========================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return bCryptHashingService.getPasswordEncoderAlgorithm(); // Strength 12 (secure)
    }

    // =========================
    // Authentication Manager
    // =========================
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // =========================
    // CORS Configuration
    // =========================
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//        return request -> {
//            CorsConfiguration config = new CorsConfiguration();
//            config.setAllowedOrigins(List.of("https://yourdomain.com"));
//            config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
//            config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
//            config.setAllowCredentials(false);
//            return config;
//        };
//    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}