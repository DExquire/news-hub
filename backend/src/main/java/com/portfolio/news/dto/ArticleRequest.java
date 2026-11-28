package com.portfolio.news.dto;

import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Incoming payload for creating/updating an article (API-first, validated).
 *  The slug is derived from the title on save. */
public record ArticleRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 500) String summary,
        String content,
        @NotBlank @Size(max = 120) String author,
        @NotNull Category category,
        @NotNull ArticleStatus status,
        boolean featured,
        @Size(max = 500) String heroImageUrl
) {}
