package com.portfolio.news.service;

import com.portfolio.news.dto.ArticleRequest;
import com.portfolio.news.dto.ArticleResponse;
import com.portfolio.news.dto.PageResponse;
import com.portfolio.news.dto.StatsResponse;
import com.portfolio.news.exception.ResourceNotFoundException;
import com.portfolio.news.mapper.ArticleMapper;
import com.portfolio.news.model.Article;
import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import com.portfolio.news.repo.ArticleRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Instant;
import java.util.Locale;

@Service
@Transactional
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository repo;

    public ArticleServiceImpl(ArticleRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> list(Category category, ArticleStatus status, String q, Pageable pageable) {
        return PageResponse.of(
                repo.search(category, status, emptyToNull(q), pageable).map(ArticleMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleResponse get(Long id) {
        return repo.findById(id).map(ArticleMapper::toResponse)
                .orElseThrow(() -> notFound(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StatsResponse stats() {
        long total = repo.count();
        long published = repo.countByStatus(ArticleStatus.PUBLISHED);
        long drafts = repo.countByStatus(ArticleStatus.DRAFT);
        return new StatsResponse(total, published, drafts, repo.countByCategory());
    }

    @Override
    public ArticleResponse create(ArticleRequest request) {
        Article article = ArticleMapper.toEntity(request);
        article.setSlug(uniqueSlug(slugify(request.title()), null));
        applyPublishedAt(article);
        return ArticleMapper.toResponse(repo.save(article));
    }

    @Override
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = repo.findById(id).orElseThrow(() -> notFound(id));
        ArticleMapper.apply(article, request);
        article.setSlug(uniqueSlug(slugify(request.title()), article.getId()));
        applyPublishedAt(article);
        return ArticleMapper.toResponse(repo.save(article));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw notFound(id);
        }
        repo.deleteById(id);
    }

    /** Stamp publishedAt the first time an article transitions to PUBLISHED. */
    private void applyPublishedAt(Article article) {
        if (article.getStatus() == ArticleStatus.PUBLISHED && article.getPublishedAt() == null) {
            article.setPublishedAt(Instant.now());
        }
    }

    /** Ensures the generated slug is unique, suffixing -2, -3, ... on collision. */
    private String uniqueSlug(String base, Long selfId) {
        String candidate = base;
        int suffix = 2;
        while (true) {
            var existing = repo.findBySlug(candidate);
            if (existing.isEmpty() || existing.get().getId().equals(selfId)) {
                return candidate;
            }
            candidate = base + "-" + suffix++;
        }
    }

    static String slugify(String title) {
        if (title == null || title.isBlank()) {
            return "article";
        }
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String slug = normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+)|(-+$)", "");
        return slug.isBlank() ? "article" : slug;
    }

    private static ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Article " + id + " not found");
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
