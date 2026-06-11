package com.masterclass.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masterclass.dto.rutube.RutubeSearchHit;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RutubeSearchJsonParser {

    private static final Logger log = LoggerFactory.getLogger(RutubeSearchJsonParser.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private RutubeSearchJsonParser() {}

    public static Optional<RutubeSearchHit> firstHit(String jsonBody) {
        if (jsonBody == null || jsonBody.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode root = MAPPER.readTree(jsonBody);
            JsonNode results = root.get("results");
            if (results == null || !results.isArray() || results.isEmpty()) {
                return Optional.empty();
            }
            for (JsonNode item : results) {
                String videoId = extractVideoId(item);
                if (videoId == null || videoId.isBlank()) {
                    continue;
                }
                String title = item.path("title").asText("");
                if (title.isBlank()) {
                    title = item.path("name").asText("");
                }
                return Optional.of(new RutubeSearchHit(videoId.trim(), title.trim()));
            }
        } catch (Exception e) {
            log.warn("Не удалось разобрать JSON Rutube search: {}", e.getMessage());
        }
        return Optional.empty();
    }

    private static String extractVideoId(JsonNode item) {
        if (item.hasNonNull("id")) {
            return item.get("id").asText();
        }
        JsonNode video = item.get("video");
        if (video != null && video.hasNonNull("id")) {
            return video.get("id").asText();
        }
        if (item.hasNonNull("video_id")) {
            return item.get("video_id").asText();
        }
        return null;
    }
}
