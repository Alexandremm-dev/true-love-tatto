package com.truelovetattoo.web;

import com.truelovetattoo.domain.Review;
import com.truelovetattoo.service.ReviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Avaliações: envio público e leitura das publicadas. */
@RestController
@RequestMapping("/api/reviews")
public class ReviewApiController {

    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReviewService reviewService;

    public ReviewApiController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** Corpo do envio de avaliação. */
    public record ReviewRequest(String name,
                                @Min(0) @Max(5) Integer rating,
                                String text,
                                String website) { }

    @GetMapping
    public Map<String, Object> list() {
        List<Map<String, Object>> items = reviewService.published().stream()
                .map(r -> Map.<String, Object>of(
                        "name", r.getName() == null ? "" : r.getName(),
                        "rating", r.getRating(),
                        "text", r.getText(),
                        "date", BR.format(r.getCreatedAt().atZone(java.time.ZoneId.systemDefault()))))
                .toList();
        return Map.of(
                "list", items,
                "total", reviewService.publishedCount(),
                "average", reviewService.average());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ReviewRequest request) {
        // Campo invisível: se vier preenchido, é robô. Responde OK sem gravar.
        if (request.website() != null && !request.website().isBlank()) {
            return ResponseEntity.ok(Map.of("ok", true));
        }
        try {
            int rating = request.rating() == null ? -1 : request.rating();
            Review saved = reviewService.submit(request.name(), rating, request.text());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("ok", true, "id", saved.getId(), "status", saved.getStatus().name()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
