package com.truelovetattoo.web;

import com.truelovetattoo.domain.PortfolioItem;
import com.truelovetattoo.domain.SiteContent;
import com.truelovetattoo.service.ContentService;
import com.truelovetattoo.service.PortfolioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Rotas públicas de leitura, usadas pelo site. */
@RestController
@RequestMapping("/api")
public class PublicApiController {

    private final ContentService contentService;
    private final PortfolioService portfolioService;

    public PublicApiController(ContentService contentService, PortfolioService portfolioService) {
        this.contentService = contentService;
        this.portfolioService = portfolioService;
    }

    @GetMapping("/content")
    public SiteContent content() {
        return contentService.get();
    }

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

    /** Categorias do portfólio, para os botões de filtro. */
    @GetMapping("/categories")
    public List<Map<String, String>> categories() {
        return List.of(PortfolioItem.Category.values()).stream()
                .map(c -> Map.of("slug", c.getSlug(), "label", c.getLabel()))
                .toList();
    }
}
