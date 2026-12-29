package com.imranbasha.shortlink.controller;

import com.imranbasha.shortlink.dto.CreateLinkRequest;
import com.imranbasha.shortlink.dto.LinkResponse;
import com.imranbasha.shortlink.dto.StatsResponse;
import com.imranbasha.shortlink.service.ShortLinkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class ShortLinkController {

    private final ShortLinkService service;

    public ShortLinkController(ShortLinkService service) {
        this.service = service;
    }

    @PostMapping("/api/links")
    public ResponseEntity<LinkResponse> create(@Valid @RequestBody CreateLinkRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/api/links")
    public List<LinkResponse> recent() {
        return service.recent();
    }

    @GetMapping("/api/links/{code}/stats")
    public StatsResponse stats(@PathVariable String code) {
        return service.stats(code);
    }

    @DeleteMapping("/api/links/{code}")
    public ResponseEntity<Void> deactivate(@PathVariable String code) {
        service.deactivate(code);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{code:[A-Za-z0-9_-]{3,32}}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest request) {
        String target = service.resolve(code,
                request.getHeader(HttpHeaders.REFERER),
                request.getHeader(HttpHeaders.USER_AGENT));
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(target)).build();
    }
}
