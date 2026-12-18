package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   @Value("${jwt.secret}") String jwtSecret)
            throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/loan/all").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/loan/*/decision").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/loan/*/audit").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/loan/apply").hasAuthority("ROLE_USER")
                .requestMatchers(HttpMethod.GET, "/api/loan/history").hasAuthority("ROLE_USER")
                .requestMatchers("/api/loan/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(new AdminJwtAuthenticationFilter(jwtSecret), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new UserJwtAuthenticationFilter(jwtSecret), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}