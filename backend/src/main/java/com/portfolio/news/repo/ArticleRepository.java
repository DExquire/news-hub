package com.portfolio.news.repo;

import com.portfolio.news.dto.CategoryCount;
import com.portfolio.news.model.Article;
import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
            select a from Article a
            where (:category is null or a.category = :category)
              and (:status is null or a.status = :status)
              and (:q is null or (
                   lower(a.title) like lower(concat('%', :q, '%'))
                or lower(coalesce(a.summary, '')) like lower(concat('%', :q, '%'))
                or lower(a.author) like lower(concat('%', :q, '%'))
              ))
            order by a.publishedAt desc nulls last, a.createdAt desc
            """)
    Page<Article> search(@Param("category") Category category,
                         @Param("status") ArticleStatus status,
                         @Param("q") String q,
                         Pageable pageable);

    long countByStatus(ArticleStatus status);

    @Query("select new com.portfolio.news.dto.CategoryCount(a.category, count(a)) " +
           "from Article a group by a.category order by a.category")
    List<CategoryCount> countByCategory();
}
