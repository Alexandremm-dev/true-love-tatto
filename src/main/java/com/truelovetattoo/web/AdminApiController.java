package com.truelovetattoo.web;

import com.truelovetattoo.domain.PortfolioItem;
import com.truelovetattoo.domain.Review;
import com.truelovetattoo.domain.SiteContent;
import com.truelovetattoo.service.ContentService;
import com.truelovetattoo.service.ImageStorageService;
import com.truelovetattoo.service.PortfolioService;
import com.truelovetattoo.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Todas as rotas do painel. O Spring Security já exige login para /api/admin/**. */
@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ContentService contentService;
    private final PortfolioService portfolioService;
    private final ReviewService reviewService;
    private final ImageStorageService images;

    public AdminApiController(ContentService contentService,
                              PortfolioService portfolioService,
                              ReviewService reviewService,
                              ImageStorageService images) {
        this.contentService = contentService;
        this.portfolioService = portfolioService;
        this.reviewService = reviewService;
        this.images = images;
    }

    private static ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }

    /* ---------- Textos ---------- */

    @PutMapping("/content")
    public ResponseEntity<?> saveContent(@RequestBody SiteContent content) {
        try {
            return ResponseEntity.ok(contentService.save(content));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    /* ---------- Fotos de destaque ---------- */

    @PostMapping("/site-image/{target}")
    public ResponseEntity<?> uploadSiteImage(@PathVariable String target,
                                             @RequestParam("image") MultipartFile image) {
        try {
            if (!"hero".equals(target) && !"artist".equals(target)) {
                return badRequest("Foto inválida.");
            }
            String previous = "hero".equals(target)
                    ? contentService.get().getHeroImage()
                    : contentService.get().getArtistImage();
            String url = images.store(image);
            images.delete(previous);
            contentService.setImage(target, url);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Não foi possível salvar a imagem."));
        }
    }

    /* ---------- Portfólio ---------- */

    @GetMapping("/portfolio")
    public List<Map<String, Object>> portfolio() {
        return portfolioService.all().stream()
                .map(item -> Map.<String, Object>of(
                        "id", item.getId(),
                        "title", item.getTitle(),
                        "category", item.getCategory().getSlug(),
                        "categoryLabel", item.getCategory().getLabel(),
                        "image", item.getImage()))
                .toList();
    }

    @PostMapping("/portfolio")
    public ResponseEntity<?> createPortfolio(@RequestParam String title,
                                             @RequestParam String category,
                                             @RequestParam("image") MultipartFile image) {
        try {
            PortfolioItem saved = portfolioService.create(title, category, image);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", saved.getId()));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Não foi possível salvar a imagem."));
        }
    }

    @PutMapping("/portfolio/{id}")
    public ResponseEntity<?> updatePortfolio(@PathVariable Long id,
                                             @RequestParam(required = false) String title,
                                             @RequestParam(required = false) String category,
                                             @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            portfolioService.update(id, title, category, image);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Não foi possível salvar a imagem."));
        }
    }

    @DeleteMapping("/portfolio/{id}")
    public ResponseEntity<?> deletePortfolio(@PathVariable Long id) {
        try {
            portfolioService.delete(id);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    /* ---------- Avaliações ---------- */

    public record ModerationRequest(String status) { }

    @GetMapping("/reviews")
    public List<Map<String, Object>> reviews() {
        return reviewService.all().stream()
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "name", r.getName() == null ? "" : r.getName(),
                        "rating", r.getRating(),
                        "text", r.getText(),
                        "status", r.getStatus().name().toLowerCase(),
                        "createdAt", BR.format(r.getCreatedAt().atZone(java.time.ZoneId.systemDefault()))))
                .toList();
    }

    @PatchMapping("/reviews/{id}")
    public ResponseEntity<?> moderate(@PathVariable Long id, @RequestBody ModerationRequest request) {
        try {
            Review.Status status = Review.Status.valueOf(
                    String.valueOf(request.status()).toUpperCase());
            reviewService.moderate(id, status);
            return ResponseEntity.ok(Map.of("ok", true));
        } catch (IllegalArgumentException e) {
            return badRequest("Status inválido.");
        }
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<?> deleteReview(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
