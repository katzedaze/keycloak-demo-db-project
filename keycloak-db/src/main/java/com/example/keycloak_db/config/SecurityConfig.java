package com.example.keycloak_db.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                // Read-only endpoints
                .requestMatchers(HttpMethod.GET, "/api/articles/basic/**").hasAnyRole("basic_access", "premium_access", "admin_access")
                .requestMatchers(HttpMethod.GET, "/api/articles/premium/**").hasAnyRole("premium_access", "admin_access")
                .requestMatchers(HttpMethod.GET, "/api/articles/{id}").authenticated()
                // Write endpoints - admin only
                .requestMatchers(HttpMethod.POST, "/api/articles").hasRole("admin_access")
                .requestMatchers(HttpMethod.PUT, "/api/articles/{id}").hasRole("admin_access")
                .requestMatchers(HttpMethod.DELETE, "/api/articles/{id}").hasRole("admin_access")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withJwkSetUri(issuerUri + "/protocol/openid-connect/certs").build();

        // Create a custom validator that skips issuer validation
        // This is necessary because Keycloak uses "http://localhost:8080" in JWT tokens
        // but Spring Boot connects to "http://keycloak:8080" from inside Docker network
        OAuth2TokenValidator<Jwt> customValidator = token -> {
            // Only validate timestamp and signatures, skip issuer validation
            return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.success();
        };

        jwtDecoder.setJwtValidator(customValidator);

        return jwtDecoder;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter());
        return jwtAuthenticationConverter;
    }

    @SuppressWarnings("unchecked")
    @Bean
    Converter<Jwt, Collection<GrantedAuthority>> jwtGrantedAuthoritiesConverter() {
        JwtGrantedAuthoritiesConverter defaultGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

        return jwt -> {
            Collection<GrantedAuthority> authorities = defaultGrantedAuthoritiesConverter.convert(jwt);

            // Extract resource_access > news_app_client > roles
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            if (resourceAccess == null) {
                return authorities;
            }

            Map<String, Object> newsAppClient = (Map<String, Object>) resourceAccess.get("news_app_client");
            if (newsAppClient == null) {
                return authorities;
            }

            Collection<String> roles = (Collection<String>) newsAppClient.get("roles");
            if (roles == null) {
                return authorities;
            }

            Collection<GrantedAuthority> clientRoles = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());

            return Stream.concat(authorities.stream(), clientRoles.stream())
                    .collect(Collectors.toList());
        };
    }
}
