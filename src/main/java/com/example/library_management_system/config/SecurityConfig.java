package com.example.library_management_system.config;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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

import com.example.library_management_system.security.CustomUserDetailsService;
import com.example.library_management_system.security.JwtAuthFilter;
import com.example.library_management_system.security.JwtService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())   // stateless token API: no cookies, no CSRF risk
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

            	    // Public frontend pages and static resources
            	    .requestMatchers(
            	        "/",
            	        "/login.html",
            	        "/dashboard.html",
            	        "/index.html",
            	        "/css/**",
            	        "/js/**",
            	        "/favicon.ico"
            	    ).permitAll()

            	    // Public authentication APIs
            	    .requestMatchers("/api/auth/**").permitAll()

                // admin only
                .requestMatchers("/api/users/**").hasRole("ADMIN")

                // "my" endpoints: any logged-in user (data comes from the token)
                .requestMatchers(HttpMethod.GET,
                        "/api/borrow/my", "/api/fines/my", "/api/reservations/my").authenticated()

                // reservations: members reserve, anyone logged in can cancel (ownership checked in service)
                .requestMatchers(HttpMethod.POST, "/api/reservations").hasRole("MEMBER")
                .requestMatchers(HttpMethod.PUT, "/api/reservations/*/cancel").authenticated()
                .requestMatchers("/api/reservations/**").hasAnyRole("ADMIN", "LIBRARIAN")

                // catalog: everyone logged in can read, staff can change
                .requestMatchers(HttpMethod.GET,
                        "/api/books/**", "/api/categories/**", "/api/authors/**").authenticated()
                .requestMatchers("/api/books/**", "/api/categories/**", "/api/authors/**")
                        .hasAnyRole("ADMIN", "LIBRARIAN")

                // staff only
                .requestMatchers("/api/members/**", "/api/borrow/**", "/api/fines/**")
                        .hasAnyRole("ADMIN", "LIBRARIAN")

                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                        writeError(res, 401, "Authentication required"))
                .accessDeniedHandler((req, res, ex) ->
                        writeError(res, 403, "You do not have permission to do this")))
            .addFilterBefore(new JwtAuthFilter(jwtService, userDetailsService),
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    private static void writeError(HttpServletResponse res, int status, String message)
            throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}