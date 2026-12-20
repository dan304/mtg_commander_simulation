package com.mtg.commander.service;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.regex.Pattern;

public final class CardArtPaths {
    private static final Pattern SAFE_JPEG = Pattern.compile("[^<>:\"/\\\\|?*\\p{Cntrl}]+\\.jpg");

    private CardArtPaths() {
    }

    public static String safeFilename(String path) {
        return path != null && SAFE_JPEG.matcher(path).matches() ? path : null;
    }

    public static String existingFilename(Path directory, String path) {
        String safe = safeFilename(path);
        return safe != null && Files.isRegularFile(directory.resolve(safe), LinkOption.NOFOLLOW_LINKS) ? safe : null;
    }
}
