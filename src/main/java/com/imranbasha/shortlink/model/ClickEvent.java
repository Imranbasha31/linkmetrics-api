package com.imranbasha.shortlink.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "click_events")
public class ClickEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "short_link_id")
    private ShortLink shortLink;

    @Column(nullable = false)
    private LocalDateTime clickedAt = LocalDateTime.now();

    @Column(length = 512)
    private String referrer;

    @Column(length = 512)
    private String userAgent;

    protected ClickEvent() {
    }

    public ClickEvent(ShortLink shortLink, String referrer, String userAgent) {
        this.shortLink = shortLink;
        this.referrer = referrer;
        this.userAgent = userAgent;
    }

    public Long getId() { return id; }
    public LocalDateTime getClickedAt() { return clickedAt; }
}
