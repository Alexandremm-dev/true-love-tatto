package com.truelovetattoo.web;

import com.truelovetattoo.service.ContentService;
import com.truelovetattoo.service.PortfolioService;
import com.truelovetattoo.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serve as páginas do painel. O acesso é controlado pelo Spring Security:
 * sem login, o visitante é enviado para /admin/login.
 */
@Controller
public class AdminController {

    private final ContentService contentService;
    private final PortfolioService portfolioService;
    private final ReviewService reviewService;

    public AdminController(ContentService contentService,
                           PortfolioService portfolioService,
                           ReviewService reviewService) {
        this.contentService = contentService;
        this.portfolioService = portfolioService;
        this.reviewService = reviewService;
    }

    @GetMapping("/admin/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping("/admin")
    public String painel() {
        return "admin/painel";
    }

}
