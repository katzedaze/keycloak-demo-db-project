package com.example.keycloak_db.controller;

import com.example.keycloak_db.dto.ArticleDto;
import com.example.keycloak_db.dto.CreateArticleRequest;
import com.example.keycloak_db.dto.UpdateArticleRequest;
import com.example.keycloak_db.entity.ArticleType;
import com.example.keycloak_db.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Slf4j
public class ArticleController {

    private final ArticleService articleService;

    /**
     * Get all basic articles - requires basic_access role
     */
    @GetMapping("/basic")
    @PreAuthorize("hasRole('basic_access')")
    public ResponseEntity<List<ArticleDto>> getAllBasicArticles(@AuthenticationPrincipal Jwt jwt) {
        log.debug("GET /api/articles/basic - Authenticated user: {}", jwt.getSubject());
        List<ArticleDto> articles = articleService.getAllBasicArticles();
        return ResponseEntity.ok(articles);
    }

    /**
     * Get all premium articles - requires premium_access role
     */
    @GetMapping("/premium")
    @PreAuthorize("hasRole('premium_access')")
    public ResponseEntity<List<ArticleDto>> getAllPremiumArticles(@AuthenticationPrincipal Jwt jwt) {
        log.debug("GET /api/articles/premium - Authenticated user: {}", jwt.getSubject());
        List<ArticleDto> articles = articleService.getAllPremiumArticles();
        return ResponseEntity.ok(articles);
    }

    /**
     * Get article by ID - requires authentication and appropriate role based on article type
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArticleDto> getArticleById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("GET /api/articles/{} - Authenticated user: {}", id, jwt.getSubject());

        ArticleDto article = articleService.getArticleById(id);

        // Check if user has appropriate role for the article type
        if (article.getType() == ArticleType.PREMIUM) {
            // Check if user has premium_access role
            if (!hasRole(jwt, "premium_access")) {
                log.warn("User {} attempted to access premium article {} without premium_access role",
                        jwt.getSubject(), id);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        } else if (article.getType() == ArticleType.BASIC) {
            // Check if user has at least basic_access role
            if (!hasRole(jwt, "basic_access") && !hasRole(jwt, "premium_access")) {
                log.warn("User {} attempted to access basic article {} without appropriate role",
                        jwt.getSubject(), id);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }

        return ResponseEntity.ok(article);
    }

    /**
     * Create a new article - admin only
     */
    @PostMapping
    @PreAuthorize("hasRole('admin_access')")
    public ResponseEntity<ArticleDto> createArticle(
            @RequestBody CreateArticleRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("POST /api/articles - Authenticated user: {}", jwt.getSubject());
        ArticleDto article = articleService.createArticle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(article);
    }

    /**
     * Update an article - admin only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin_access')")
    public ResponseEntity<ArticleDto> updateArticle(
            @PathVariable Long id,
            @RequestBody UpdateArticleRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("PUT /api/articles/{} - Authenticated user: {}", id, jwt.getSubject());
        ArticleDto article = articleService.updateArticle(id, request);
        return ResponseEntity.ok(article);
    }

    /**
     * Delete an article - admin only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin_access')")
    public ResponseEntity<Void> deleteArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        log.debug("DELETE /api/articles/{} - Authenticated user: {}", id, jwt.getSubject());
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Helper method to check if user has a specific role
     */
    @SuppressWarnings("unchecked")
    private boolean hasRole(Jwt jwt, String roleName) {
        try {
            var resourceAccess = jwt.getClaimAsMap("resource_access");
            if (resourceAccess == null) {
                return false;
            }

            var newsAppClient = (java.util.Map<String, Object>) resourceAccess.get("news_app_client");
            if (newsAppClient == null) {
                return false;
            }

            var roles = (java.util.List<String>) newsAppClient.get("roles");
            if (roles == null) {
                return false;
            }

            return roles.contains(roleName);
        } catch (Exception e) {
            log.error("Error checking role: {}", e.getMessage());
            return false;
        }
    }
}
