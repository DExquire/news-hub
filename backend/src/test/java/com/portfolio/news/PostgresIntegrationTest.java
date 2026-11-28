package com.portfolio.news;

import com.portfolio.news.repo.ArticleRepository;
import com.portfolio.news.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Boots the full app against a real PostgreSQL (via Testcontainers) using the "postgres" profile,
 * verifying that Flyway migrations apply and seed data lands. Requires a running Docker engine
 * (OrbStack / Docker Desktop locally; preinstalled on CI runners).
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class PostgresIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    ArticleRepository articles;

    @Autowired
    UserRepository users;

    @Test
    void flywayMigratesAndSeeds() {
        assertTrue(articles.count() >= 12, "Flyway seed (V2) should have inserted articles");
        assertTrue(users.count() >= 3, "V3 / UserSeeder should have created default accounts");
    }
}
