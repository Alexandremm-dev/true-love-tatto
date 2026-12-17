package com.truelovetattoo.service;

import com.truelovetattoo.domain.PortfolioItem;
import com.truelovetattoo.repository.PortfolioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/** Regras do portfólio: adicionar, substituir foto, editar e remover. */
@Service
public class PortfolioService {

    private final PortfolioRepository repository;
    private final ImageStorageService images;

    public PortfolioService(PortfolioRepository repository, ImageStorageService images) {
        this.repository = repository;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public List<PortfolioItem> all() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public PortfolioItem create(String title, String categorySlug, MultipartFile image) throws IOException {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isEmpty()) throw new IllegalArgumentException("Informe o título da tatuagem.");
        if (cleanTitle.length() > 120) cleanTitle = cleanTitle.substring(0, 120);

        PortfolioItem item = new PortfolioItem();
        item.setTitle(cleanTitle);
        item.setCategory(PortfolioItem.Category.fromSlug(categorySlug));
        item.setImage(images.store(image));
        return repository.save(item);
    }

    /** Substitui os dados e, quando enviada, a foto (a antiga é apagada). */
    @Transactional
    public PortfolioItem update(Long id, String title, String categorySlug, MultipartFile image) throws IOException {
        PortfolioItem item = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tatuagem não encontrada."));

        if (title != null && !title.isBlank()) {
            String cleanTitle = title.trim();
            item.setTitle(cleanTitle.length() > 120 ? cleanTitle.substring(0, 120) : cleanTitle);
        }
        if (categorySlug != null && !categorySlug.isBlank()) {
            item.setCategory(PortfolioItem.Category.fromSlug(categorySlug));
        }
        if (image != null && !image.isEmpty()) {
            String old = item.getImage();
            item.setImage(images.store(image));
            images.delete(old);
        }
        return repository.save(item);
    }

    @Transactional
    public void delete(Long id) {
        PortfolioItem item = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tatuagem não encontrada."));
        repository.delete(item);
        images.delete(item.getImage());
    }
}
