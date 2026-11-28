package com.portfolio.news.service;

import com.portfolio.news.dto.ArticleRequest;
import com.portfolio.news.dto.ArticleResponse;
import com.portfolio.news.dto.PageResponse;
import com.portfolio.news.dto.StatsResponse;
import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import org.springframework.data.domain.Pageable;

public interface ArticleService {
    PageResponse<ArticleResponse> list(Category category, ArticleStatus status, String q, Pageable pageable);
    ArticleResponse get(Long id);
    StatsResponse stats();
    ArticleResponse create(ArticleRequest request);
    ArticleResponse update(Long id, ArticleRequest request);
    void delete(Long id);
}
