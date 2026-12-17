package com.truelovetattoo.repository;

import com.truelovetattoo.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByStatusOrderByCreatedAtDesc(Review.Status status);

    List<Review> findAllByOrderByCreatedAtDesc();

    long countByStatus(Review.Status status);

    /** Média das avaliações publicadas (0 quando não há nenhuma). */
    @Query("select coalesce(avg(r.rating), 0) from Review r where r.status = 'APPROVED'")
    double averageApproved();
}
