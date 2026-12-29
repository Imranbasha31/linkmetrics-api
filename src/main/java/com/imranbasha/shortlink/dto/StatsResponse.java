package com.imranbasha.shortlink.dto;

import java.time.LocalDateTime;

public record StatsResponse(
        String code,
        String originalUrl,
        long totalClicks,
        long clicksLast7Days,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {
}
