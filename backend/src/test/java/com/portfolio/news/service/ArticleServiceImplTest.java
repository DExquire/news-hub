package com.portfolio.news.service;

import com.portfolio.news.dto.ArticleRequest;
import com.portfolio.news.dto.ArticleResponse;
import com.portfolio.news.dto.CategoryCount;
import com.portfolio.news.dto.StatsResponse;
import com.portfolio.news.exception.ResourceNotFoundException;
import com.portfolio.news.model.Article;
import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import com.portfolio.news.repo.ArticleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceImplTest {

    @Mock
    ArticleRepository repo;

    @InjectMocks
    ArticleServiceImpl service;

    private static ArticleRequest request(String title, ArticleStatus status) {
        return new ArticleRequest(title, "summary", "content", "Reporter",
                Category.TECH, status, false, null);
    }

    @Test
    void getThrowsWhenMissing() {
        when(repo.findById(42L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(42L));
    }

    @Test
    void statsAggregatesTotalsAndByCategory() {
        when(repo.count()).thenReturn(5L);
        when(repo.countByStatus(ArticleStatus.PUBLISHED)).thenReturn(3L);
        when(repo.countByStatus(ArticleStatus.DRAFT)).thenReturn(2L);
        when(repo.countByCategory()).thenReturn(List.of(
                new CategoryCount(Category.TECH, 3L),
                new CategoryCount(Category.WORLD, 2L)));

        StatsResponse stats = service.stats();

        assertEquals(5, stats.total());
        assertEquals(3, stats.published());
        assertEquals(2, stats.drafts());
        assertEquals(2, stats.byCategory().size());
        assertEquals(Category.TECH, stats.byCategory().get(0).category());
    }

    @Test
    void createGeneratesSlugAndStampsPublishedAt() {
        when(repo.findBySlug(any())).thenReturn(Optional.empty());
        when(repo.save(any(Article.class))).thenAnswer(inv -> inv.getArgument(0));

        ArticleResponse r = service.create(request("Hello, World! A New Era", ArticleStatus.PUBLISHED));

        assertEquals("hello-world-a-new-era", r.slug());
        assertNotNull(r.publishedAt(), "publishedAt should be stamped when status is PUBLISHED");
    }

    @Test
    void createDraftDoesNotStampPublishedAt() {
        when(repo.findBySlug(any())).thenReturn(Optional.empty());
        when(repo.save(any(Article.class))).thenAnswer(inv -> inv.getArgument(0));

        ArticleResponse r = service.create(request("Pending Story", ArticleStatus.DRAFT));

        assertEquals("pending-story", r.slug());
        assertNull(r.publishedAt());
    }

    @Test
    void slugifyNormalisesAndTrims() {
        assertEquals("uber-die-zukunft", ArticleServiceImpl.slugify("  Über die  Zukunft!! "));
        assertEquals("article", ArticleServiceImpl.slugify("   "));
    }
}
