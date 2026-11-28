package com.portfolio.news.dto;

import java.util.List;

public record StatsResponse(
        long total,
        long published,
        long drafts,
        List<CategoryCount> byCategory
) {}
