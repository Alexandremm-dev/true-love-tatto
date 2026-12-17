package com.truelovetattoo.service;

import com.truelovetattoo.domain.Review;
import com.truelovetattoo.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Envio, listagem e moderação das avaliações. */
@Service
public class ReviewService {

    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Review submit(String name, int rating, String text) {
        if (rating < 0 || rating > 5)
            throw new IllegalArgumentException("Selecione uma nota de 0 a 5 estrelas.");
        String body = text == null ? "" : text.trim();
        if (body.length() < 10)
            throw new IllegalArgumentException("Escreva pelo menos 10 caracteres na avaliação.");
        if (body.length() > 1000) body = body.substring(0, 1000);

        Review review = new Review();
        String cleanName = name == null ? "" : name.trim();
        review.setName(cleanName.isEmpty() ? null : cleanName.substring(0, Math.min(60, cleanName.length())));
        review.setRating(rating);
        review.setText(body);
        review.setStatus(Review.Status.PENDING); // só aparece no site depois de aprovada
        return repository.save(review);
    }

    @Transactional(readOnly = true)
    public List<Review> published() {
        return repository.findByStatusOrderByCreatedAtDesc(Review.Status.APPROVED);
    }

    @Transactional(readOnly = true)
    public List<Review> all() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long publishedCount() {
        return repository.countByStatus(Review.Status.APPROVED);
    }

    @Transactional(readOnly = true)
    public double average() {
        return repository.averageApproved();
    }

    @Transactional
    public void moderate(Long id, Review.Status status) {
        Review review = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Avaliação não encontrada."));
        review.setStatus(status);
        repository.save(review);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
