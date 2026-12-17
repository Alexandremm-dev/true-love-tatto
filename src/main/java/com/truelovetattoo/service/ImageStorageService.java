package com.truelovetattoo.service;

import com.truelovetattoo.config.AppProperties;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

/**
 * Guarda as fotos enviadas pelo painel.
 * Cada imagem é redimensionada para no máximo 1600px e salva em WebP,
 * o que reduz bastante o peso da página no celular.
 */
@Service
public class ImageStorageService {

    private static final Set<String> ALLOWED = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/heic", "image/heif");

    private final Path root;

    public ImageStorageService(AppProperties props) throws IOException {
        this.root = Paths.get(props.getUploadsDir()).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public Path getRoot() { return root; }

    /** Salva a imagem e devolve a URL pública (ex.: /uploads/abc123.webp). */
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Envie uma imagem.");
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!ALLOWED.contains(type)) throw new IllegalArgumentException("Formato de imagem não suportado.");

        String name = UUID.randomUUID().toString().replace("-", "") + ".webp";
        Path target = root.resolve(name).normalize();
        if (!target.startsWith(root)) throw new IllegalArgumentException("Caminho de arquivo inválido.");

        try (InputStream in = file.getInputStream()) {
            Thumbnails.of(in)
                    .size(1600, 1600)
                    .outputFormat("webp")
                    .outputQuality(0.8)
                    .toFile(target.toFile());
        }
        return "/uploads/" + name;
    }

    /** Apaga uma foto antiga quando ela é substituída. */
    public void delete(String url) {
        if (url == null || !url.startsWith("/uploads/")) return;
        String name = Paths.get(url.substring("/uploads/".length())).getFileName().toString();
        try {
            Files.deleteIfExists(root.resolve(name));
        } catch (IOException ignored) {
            // arquivo já removido ou em uso: não interrompe a operação
        }
    }
}
