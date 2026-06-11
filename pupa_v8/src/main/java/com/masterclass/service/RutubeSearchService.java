package com.masterclass.service;

import com.masterclass.dto.rutube.RutubeSearchHit;
import com.masterclass.util.RutubeSearchJsonParser;
import java.time.Duration;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class RutubeSearchService {

    private static final Logger log = LoggerFactory.getLogger(RutubeSearchService.class);

    private final RestTemplateBuilder restTemplateBuilder;
    private final String searchBaseUrl;
    private final boolean mockSearch;

    public RutubeSearchService(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${app.rutube.search-base-url}") String searchBaseUrl,
            @Value("${app.rutube.mock-search:false}") boolean mockSearch) {
        this.restTemplateBuilder = restTemplateBuilder;
        this.searchBaseUrl = searchBaseUrl;
        this.mockSearch = mockSearch;
    }

    public Optional<RutubeSearchHit> searchFirstVideo(String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }
        if (mockSearch) {
            return Optional.of(new RutubeSearchHit("e2e-mock-rutube-video-id", "Тестовое видео: " + trimmed));
        }

        var uri = UriComponentsBuilder.fromUriString(searchBaseUrl)
                .queryParam("query", trimmed)
                .queryParam("page", 1)
                .queryParam("limit", 20)
                .queryParam("format", "json")
                .build()
                .encode()
                .toUri();

        var rest = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(15))
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.set(
                HttpHeaders.USER_AGENT,
                "Mozilla/5.0 (compatible; MasterClassApp/1.0; +https://localhost)");
        headers.set(HttpHeaders.ACCEPT, "application/json");

        try {
            ResponseEntity<String> response =
                    rest.exchange(uri, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                log.warn("Rutube search HTTP {} для query={}", response.getStatusCode(), trimmed);
                return Optional.empty();
            }
            return RutubeSearchJsonParser.firstHit(response.getBody());
        } catch (RestClientException e) {
            log.warn("Ошибка запроса Rutube search для '{}': {}", trimmed, e.getMessage());
            return Optional.empty();
        }
    }
}
