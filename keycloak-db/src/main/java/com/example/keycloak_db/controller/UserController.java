package com.example.keycloak_db.controller;

import com.example.keycloak_db.dto.CreateUserRequest;
import com.example.keycloak_db.dto.UserDto;
import com.example.keycloak_db.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers(@AuthenticationPrincipal Jwt jwt) {
        log.debug("GET /api/users - Authenticated user: {}", jwt.getSubject());
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("GET /api/users/{} - Authenticated user: {}", id, jwt.getSubject());
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @RequestBody CreateUserRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("POST /api/users - Authenticated user: {}", jwt.getSubject());
        UserDto user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("DELETE /api/users/{} - Authenticated user: {}", id, jwt.getSubject());
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
