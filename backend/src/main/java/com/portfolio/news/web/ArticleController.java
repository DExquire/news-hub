package com.portfolio.news.web;

import com.portfolio.news.dto.ArticleRequest;
import com.portfolio.news.dto.ArticleResponse;
import com.portfolio.news.dto.PageResponse;
import com.portfolio.news.dto.StatsResponse;
import com.portfolio.news.model.ArticleStatus;
import com.portfolio.news.model.Category;
import com.portfolio.news.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@Tag(name = "Articles", description = "Editorial article catalogue")
public class ArticleController {

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List articles (paged, filterable by category, status and free-text query)")
    public PageResponse<ArticleResponse> list(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) ArticleStatus status,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 12) Pageable pageable) {
        return service.list(category, status, q, pageable);
    }

    @GetMapping("/stats")
    @Operation(summary = "Aggregate editorial statistics")
    public StatsResponse stats() {
        return service.stats();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single article by id")
    public ArticleResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an article (EDITOR or ADMIN)")
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing article (EDITOR or ADMIN)")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an article (ADMIN only)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
