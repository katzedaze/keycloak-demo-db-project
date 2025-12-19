package com.example.keycloak_db.dto;

import com.example.keycloak_db.entity.ArticleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDto {

    private Long id;
    private String title;
    private String content;
    private ArticleType type;
    private String author;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
