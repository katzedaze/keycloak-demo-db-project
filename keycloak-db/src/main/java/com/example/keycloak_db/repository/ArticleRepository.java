package com.example.keycloak_db.repository;

import com.example.keycloak_db.entity.Article;
import com.example.keycloak_db.entity.ArticleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByType(ArticleType type);

    List<Article> findByTypeOrderByCreatedAtDesc(ArticleType type);
}
