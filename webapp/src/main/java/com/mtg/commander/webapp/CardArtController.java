package com.mtg.commander.webapp;

import com.mtg.commander.service.CardArtPaths;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardArtController {
    private final Path directory;

    public CardArtController(@Value("${card-arts.directory:art-images}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    @GetMapping("/api/card-art/{filename:.+}")
    public ResponseEntity<Resource> image(@PathVariable String filename) throws IOException {
        if (CardArtPaths.safeFilename(filename) == null || !Files.isDirectory(directory)) {
            return ResponseEntity.notFound().build();
        }
        Path root = directory.toRealPath();
        Path file = root.resolve(filename).normalize();
        if (!root.equals(file.getParent()) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new InputStreamResource(Files.newInputStream(file, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS));
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(resource);
    }
}
