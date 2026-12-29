package com.imranbasha.shortlink.dto;

import com.imranbasha.shortlink.model.ShortLink;
import java.time.LocalDateTime;

public record LinkResponse(
        String code,
        String shortUrl,
        String originalUrl,
        boolean customAlias,
        boolean active,
        long clickCount,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
) {
    public static LinkResponse from(ShortLink link, String baseUrl) {
        return new LinkResponse(
                link.getCode(),
                baseUrl + "/" + link.getCode(),
                link.getOriginalUrl(),
                link.isCustomAlias(),
                link.isActive(),
                link.getClickCount(),
                link.getCreatedAt(),
                link.getExpiresAt());
    }
}
