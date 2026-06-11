package com.masterclass.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RutubeSearchJsonParserTest {

    @Test
    void parsesResultsArrayWithIdAndTitle() {
        String json =
                """
                {"count":1,"results":[{"id":"abc123video","title":"Как связать шапку"}],"current_page":1}
                """;
        var hit = RutubeSearchJsonParser.firstHit(json);
        assertTrue(hit.isPresent());
        assertEquals("abc123video", hit.get().videoId());
        assertEquals("Как связать шапку", hit.get().title());
    }

    @Test
    void returnsEmptyForNoResults() {
        assertTrue(RutubeSearchJsonParser.firstHit("{\"count\":0,\"results\":[]}").isEmpty());
    }

    @Test
    void parsesNestedVideoObject() {
        String json = """
                {"results":[{"video":{"id":"vid-nested"},"title":"Оригами"}]}
                """;
        var hit = RutubeSearchJsonParser.firstHit(json);
        assertTrue(hit.isPresent());
        assertEquals("vid-nested", hit.get().videoId());
    }
}
