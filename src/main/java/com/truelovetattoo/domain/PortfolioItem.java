package com.truelovetattoo.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** Uma tatuagem do portfólio. */
@Entity
@Table(name = "portfolio_item")
public class PortfolioItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category = Category.REALISMO;

    @Column(nullable = false, length = 300)
    private String image;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    /** Categorias do portfólio, na ordem exibida no site. */
    public enum Category {
        REALISMO("realismo", "Realismo"),
        MASCULINAS("masculinas", "Tatuagens masculinas"),
        FEMININAS("femininas", "Tatuagens femininas"),
        FECHAMENTOS("fechamentos", "Fechamentos"),
        RECENTES("recentes", "Trabalhos recentes");

        private final String slug;
        private final String label;

        Category(String slug, String label) { this.slug = slug; this.label = label; }

        public String getSlug() { return slug; }
        public String getLabel() { return label; }

        public static Category fromSlug(String slug) {
            for (Category c : values()) if (c.slug.equals(slug)) return c;
            throw new IllegalArgumentException("Categoria inválida: " + slug);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
