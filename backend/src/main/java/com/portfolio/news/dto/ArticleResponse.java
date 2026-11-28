package com.portfolio.news.dto;

import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;

import java.time.Instant;

/** Outgoing representation of an article. */
public record ArticleResponse(
        Long id,
        String title,
        String slug,
        String summary,
        String content,
        String author,
        Category category,
        ArticleStatus status,
        boolean featured,
        String heroImageUrl,
        Instant publishedAt,
        Instant createdAt,
        Instant updatedAt
) {}
