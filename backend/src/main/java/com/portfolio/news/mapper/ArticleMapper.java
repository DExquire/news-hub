package com.portfolio.news.mapper;

import com.portfolio.news.dto.ArticleRequest;
import com.portfolio.news.dto.ArticleResponse;
import com.portfolio.news.model.Article;

/** Maps between the Article entity and its API DTOs. */
public final class ArticleMapper {

    private ArticleMapper() {}

    public static ArticleResponse toResponse(Article a) {
        return new ArticleResponse(
                a.getId(), a.getTitle(), a.getSlug(), a.getSummary(), a.getContent(),
                a.getAuthor(), a.getCategory(), a.getStatus(), a.isFeatured(),
                a.getHeroImageUrl(), a.getPublishedAt(), a.getCreatedAt(), a.getUpdatedAt()
        );
    }

    public static Article toEntity(ArticleRequest r) {
        Article a = new Article();
        apply(a, r);
        return a;
    }

    /** Applies editable fields from the request. The slug and publishedAt are managed by the service. */
    public static void apply(Article a, ArticleRequest r) {
        a.setTitle(r.title());
        a.setSummary(r.summary());
        a.setContent(r.content());
        a.setAuthor(r.author());
        a.setCategory(r.category());
        a.setStatus(r.status());
        a.setFeatured(r.featured());
        a.setHeroImageUrl(r.heroImageUrl());
    }
}
