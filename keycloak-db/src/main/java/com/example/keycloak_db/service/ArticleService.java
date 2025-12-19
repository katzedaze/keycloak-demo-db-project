package com.example.keycloak_db.service;

import com.example.keycloak_db.dto.ArticleDto;
import com.example.keycloak_db.dto.CreateArticleRequest;
import com.example.keycloak_db.dto.UpdateArticleRequest;
import com.example.keycloak_db.entity.Article;
import com.example.keycloak_db.entity.ArticleType;
import com.example.keycloak_db.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleService {

    private final ArticleRepository articleRepository;

    @Transactional(readOnly = true)
    public List<ArticleDto> getAllBasicArticles() {
        log.debug("Fetching all basic articles");
        return articleRepository.findByTypeOrderByCreatedAtDesc(ArticleType.BASIC).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ArticleDto> getAllPremiumArticles() {
        log.debug("Fetching all premium articles");
        return articleRepository.findByTypeOrderByCreatedAtDesc(ArticleType.PREMIUM).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ArticleDto getArticleById(Long id) {
        log.debug("Fetching article with id: {}", id);
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
        return convertToDto(article);
    }

    @Transactional
    public ArticleDto createArticle(CreateArticleRequest request) {
        log.debug("Creating article with title: {}", request.getTitle());

        Article article = Article.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .type(request.getType())
                .author(request.getAuthor())
                .build();

        Article savedArticle = articleRepository.save(article);
        log.info("Article created with id: {}", savedArticle.getId());

        return convertToDto(savedArticle);
    }

    @Transactional
    public ArticleDto updateArticle(Long id, UpdateArticleRequest request) {
        log.debug("Updating article with id: {}", id);

        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));

        if (request.getTitle() != null) {
            article.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            article.setContent(request.getContent());
        }
        if (request.getType() != null) {
            article.setType(request.getType());
        }
        if (request.getAuthor() != null) {
            article.setAuthor(request.getAuthor());
        }

        Article updatedArticle = articleRepository.save(article);
        log.info("Article updated with id: {}", updatedArticle.getId());

        return convertToDto(updatedArticle);
    }

    @Transactional
    public void deleteArticle(Long id) {
        log.debug("Deleting article with id: {}", id);
        if (!articleRepository.existsById(id)) {
            throw new RuntimeException("Article not found with id: " + id);
        }
        articleRepository.deleteById(id);
        log.info("Article deleted with id: {}", id);
    }

    private ArticleDto convertToDto(Article article) {
        return ArticleDto.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .type(article.getType())
                .author(article.getAuthor())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }
}
