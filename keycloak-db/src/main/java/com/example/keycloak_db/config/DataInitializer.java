package com.example.keycloak_db.config;

import com.example.keycloak_db.entity.Article;
import com.example.keycloak_db.entity.ArticleType;
import com.example.keycloak_db.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(ArticleRepository articleRepository) {
        return args -> {
            if (articleRepository.count() == 0) {
                log.info("Initializing sample articles...");

                // Create basic articles
                Article basic1 = Article.builder()
                        .title("Introduction to Spring Boot")
                        .content("Spring Boot makes it easy to create stand-alone, production-grade Spring based Applications that you can \"just run\". This article covers the basics of Spring Boot.")
                        .type(ArticleType.BASIC)
                        .author("John Doe")
                        .build();

                Article basic2 = Article.builder()
                        .title("Getting Started with Docker")
                        .content("Docker is a platform for developers and sysadmins to develop, deploy, and run applications with containers. Learn the fundamentals of containerization.")
                        .type(ArticleType.BASIC)
                        .author("Jane Smith")
                        .build();

                Article basic3 = Article.builder()
                        .title("REST API Best Practices")
                        .content("Learn the best practices for designing and implementing RESTful APIs. This guide covers everything from naming conventions to error handling.")
                        .type(ArticleType.BASIC)
                        .author("Bob Johnson")
                        .build();

                Article basic4 = Article.builder()
                        .title("Database Design Fundamentals")
                        .content("Understanding database design is crucial for building scalable applications. This article covers normalization, relationships, and indexing strategies.")
                        .type(ArticleType.BASIC)
                        .author("Alice Williams")
                        .build();

                Article basic5 = Article.builder()
                        .title("Version Control with Git")
                        .content("Git is the most popular version control system. Learn essential Git commands and workflows for collaborative software development.")
                        .type(ArticleType.BASIC)
                        .author("Charlie Brown")
                        .build();

                // Create premium articles
                Article premium1 = Article.builder()
                        .title("Advanced Spring Security with OAuth2 and JWT")
                        .content("Deep dive into securing Spring Boot applications with OAuth2 and JWT. This comprehensive guide covers authentication, authorization, and role-based access control with Keycloak integration.")
                        .type(ArticleType.PREMIUM)
                        .author("Dr. Emily Chen")
                        .build();

                Article premium2 = Article.builder()
                        .title("Microservices Architecture Patterns")
                        .content("Explore advanced microservices patterns including service mesh, circuit breakers, saga patterns, and event-driven architecture. Learn how to build resilient distributed systems.")
                        .type(ArticleType.PREMIUM)
                        .author("Michael Anderson")
                        .build();

                Article premium3 = Article.builder()
                        .title("Performance Optimization in Production")
                        .content("Master the art of performance tuning for production applications. This guide covers profiling, caching strategies, database optimization, and JVM tuning techniques.")
                        .type(ArticleType.PREMIUM)
                        .author("Sarah Martinez")
                        .build();

                Article premium4 = Article.builder()
                        .title("Kubernetes in Production: Advanced Topics")
                        .content("Take your Kubernetes skills to the next level. Learn about advanced scheduling, custom resources, operators, service mesh integration, and multi-cluster management.")
                        .type(ArticleType.PREMIUM)
                        .author("David Lee")
                        .build();

                Article premium5 = Article.builder()
                        .title("Building Event-Driven Systems with Kafka")
                        .content("Comprehensive guide to building scalable event-driven architectures using Apache Kafka. Covers topics like stream processing, exactly-once semantics, and KSQL.")
                        .type(ArticleType.PREMIUM)
                        .author("Jennifer Taylor")
                        .build();

                // Save all articles
                articleRepository.save(basic1);
                articleRepository.save(basic2);
                articleRepository.save(basic3);
                articleRepository.save(basic4);
                articleRepository.save(basic5);
                articleRepository.save(premium1);
                articleRepository.save(premium2);
                articleRepository.save(premium3);
                articleRepository.save(premium4);
                articleRepository.save(premium5);

                log.info("Sample articles initialized successfully: 5 basic articles and 5 premium articles");
            } else {
                log.info("Articles already exist, skipping initialization");
            }
        };
    }
}
