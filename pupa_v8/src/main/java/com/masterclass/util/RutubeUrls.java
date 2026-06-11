package com.masterclass.util;

public final class RutubeUrls {

    private RutubeUrls() {}

    public static String buildEmbedUrl(String videoId) {
        String id = videoId.trim();
        return "https://rutube.ru/play/embed/" + id + "/";
    }
}
