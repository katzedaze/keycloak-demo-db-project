package com.example.keycloak_db.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
@Slf4j
public class PublicController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.debug("GET /api/public/health");
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "service", "keycloak-db"
        ));
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> info() {
        log.debug("GET /api/public/info");
        return ResponseEntity.ok(Map.of(
                "application", "Keycloak Demo with PostgreSQL",
                "version", "1.0.0",
                "description", "Spring Boot application with Keycloak authentication and PostgreSQL database"
        ));
    }
}
