package com.truelovetattoo.web;

import com.truelovetattoo.service.ImageStorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Entrega as fotos guardadas fora do pacote da aplicação. */
@RestController
public class UploadController {

    private final ImageStorageService images;

    public UploadController(ImageStorageService images) {
        this.images = images;
    }

    @GetMapping("/uploads/{name}")
    public ResponseEntity<Resource> serve(@PathVariable String name) throws IOException {
        Path file = images.getRoot().resolve(name).normalize();
        if (!file.startsWith(images.getRoot()) || !Files.isReadable(file)) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new UrlResource(file.toUri());
        String type = Files.probeContentType(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=2592000, immutable")
                .contentType(MediaType.parseMediaType(type == null ? "image/webp" : type))
                .body(resource);
    }
}
