package com.portfolio.news.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {}
