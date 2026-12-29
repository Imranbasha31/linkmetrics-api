package com.imranbasha.shortlink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record CreateLinkRequest(
        @NotBlank(message = "url is required")
        @Size(max = 2048, message = "url is too long")
        String url,

        @Pattern(regexp = "^[A-Za-z0-9_-]{3,32}$",
                 message = "customAlias must be 3-32 characters: letters, numbers, - or _")
        String customAlias,

        LocalDateTime expiresAt
) {
}
