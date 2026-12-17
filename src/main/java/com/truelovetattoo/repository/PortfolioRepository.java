package com.truelovetattoo.repository;

import com.truelovetattoo.domain.PortfolioItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PortfolioRepository extends JpaRepository<PortfolioItem, Long> {

    List<PortfolioItem> findAllByOrderByCreatedAtDesc();

    long countByCategory(PortfolioItem.Category category);
}
