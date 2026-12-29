package com.imranbasha.shortlink.service;

import com.imranbasha.shortlink.dto.CreateLinkRequest;
import com.imranbasha.shortlink.dto.LinkResponse;
import com.imranbasha.shortlink.dto.StatsResponse;
import com.imranbasha.shortlink.exception.ApiException;
import com.imranbasha.shortlink.model.ClickEvent;
import com.imranbasha.shortlink.model.ShortLink;
import com.imranbasha.shortlink.repository.ClickEventRepository;
import com.imranbasha.shortlink.repository.ShortLinkRepository;
import com.imranbasha.shortlink.util.Base62Codec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ShortLinkService {

    private static final Set<String> RESERVED = Set.of(
            "api", "actuator", "h2-console", "swagger-ui", "health", "admin");

    private final ShortLinkRepository links;
    private final ClickEventRepository clicks;
    private final String baseUrl;

    public ShortLinkService(ShortLinkRepository links,
                            ClickEventRepository clicks,
                            @Value("${app.base-url}") String baseUrl) {
        this.links = links;
        this.clicks = clicks;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Transactional
    public LinkResponse create(CreateLinkRequest request) {
        String url = validateUrl(request.url());
        if (request.expiresAt() != null && request.expiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "expiresAt must be in the future");
        }

        if (request.customAlias() != null && !request.customAlias().isBlank()) {
            String alias = request.customAlias().trim();
            if (RESERVED.contains(alias.toLowerCase())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "customAlias is reserved: " + alias);
            }
            if (links.existsByCode(alias)) {
                throw new ApiException(HttpStatus.CONFLICT, "customAlias already taken: " + alias);
            }
            ShortLink saved = links.save(new ShortLink(alias, url, true, request.expiresAt()));
            return LinkResponse.from(saved, baseUrl);
        }

        // Save first with a temporary unique code, then derive the real
        // code from the generated id. Base62(id) is collision-free by design.
        ShortLink draft = links.save(new ShortLink("tmp-" + System.nanoTime(), url, false, request.expiresAt()));
        draft.setCode(Base62Codec.encode(draft.getId()));
        return LinkResponse.from(links.save(draft), baseUrl);
    }

    @Transactional
    public String resolve(String code, String referrer, String userAgent) {
        ShortLink link = findOrThrow(code);
        if (!link.isActive()) {
            throw new ApiException(HttpStatus.GONE, "This link has been deactivated");
        }
        if (link.isExpired()) {
            throw new ApiException(HttpStatus.GONE, "This link has expired");
        }
        link.registerClick();
        links.save(link);
        clicks.save(new ClickEvent(link, trim(referrer), trim(userAgent)));
        return link.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public StatsResponse stats(String code) {
        ShortLink link = findOrThrow(code);
        long last7 = clicks.countByShortLinkAndClickedAtAfter(link, LocalDateTime.now().minusDays(7));
        return new StatsResponse(link.getCode(), link.getOriginalUrl(), link.getClickCount(),
                last7, link.isActive(), link.getCreatedAt(), link.getExpiresAt());
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> recent() {
        return links.findTop20ByOrderByCreatedAtDesc().stream()
                .map(link -> LinkResponse.from(link, baseUrl))
                .toList();
    }

    @Transactional
    public void deactivate(String code) {
        ShortLink link = findOrThrow(code);
        link.deactivate();
        links.save(link);
    }

    private ShortLink findOrThrow(String code) {
        return links.findByCode(code)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No link found for code: " + code));
    }

    private String validateUrl(String raw) {
        try {
            URI uri = URI.create(raw.trim());
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "url must be a valid http or https URL");
            }
            return uri.toString();
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "url must be a valid http or https URL");
        }
    }

    private String trim(String value) {
        if (value == null) return null;
        return value.length() > 512 ? value.substring(0, 512) : value;
    }
}
