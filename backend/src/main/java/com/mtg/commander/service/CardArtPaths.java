package com.mtg.commander.service;

import java.util.regex.Pattern;

public final class CardArtPaths {
    private static final Pattern SAFE_JPEG = Pattern.compile("[^<>:\"/\\\\|?*\\p{Cntrl}]+\\.jpg");

    private CardArtPaths() {
    }

    public static String safeFilename(String path) {
        return path != null && SAFE_JPEG.matcher(path).matches() ? path : null;
    }
}
