package com.portfolio.news.dto;

import com.portfolio.news.model.Category;

/** One row of the per-category breakdown in the stats endpoint. */
public record CategoryCount(
        Category category,
        long count
) {}
