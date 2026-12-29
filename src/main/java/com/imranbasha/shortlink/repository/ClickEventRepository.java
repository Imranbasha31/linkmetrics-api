package com.imranbasha.shortlink.repository;

import com.imranbasha.shortlink.model.ClickEvent;
import com.imranbasha.shortlink.model.ShortLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    long countByShortLinkAndClickedAtAfter(ShortLink shortLink, LocalDateTime after);
}
