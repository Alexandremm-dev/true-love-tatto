package com.truelovetattoo.domain;

import jakarta.persistence.*;

/**
 * Conteúdo editável do site. Uma única linha (id = 1) guarda todos os textos,
 * contatos e caminhos das fotos de destaque.
 */
@Entity
@Table(name = "site_content")
public class SiteContent {

    @Id
    private Long id = 1L;

    @Column(nullable = false, length = 60)  private String brand = "TRUE LOVE TATTOO";
    @Column(nullable = false, length = 60)  private String artistName = "Rafael";
    @Column(nullable = false, length = 60)  private String specialty = "Realismo";
    @Column(nullable = false, length = 120) private String heroPhrase = "Eternizo memórias na pele";
    @Column(nullable = false, length = 120) private String location = "Itaquera, São Paulo";
    @Column(nullable = false, length = 120) private String attendance = "Somente com hora marcada";
    @Column(nullable = false, length = 120) private String aboutTitle = "Sobre o artista";

    @Column(nullable = false, length = 2000)
    private String aboutText =
        "Sou Rafael, tatuador especializado em realismo e fundador da True Love Tattoo. " +
        "Cada projeto começa com uma conversa: entender a história por trás da imagem é o que " +
        "transforma uma tatuagem em memória. Trabalho com dedicação total a cada cliente, " +
        "atendimento exclusivo e biossegurança rigorosa.";

    @Column(nullable = false, length = 20)  private String whatsapp = "5511900000000";
    @Column(nullable = false, length = 400)
    private String whatsappMessage =
        "Olá, Rafael! Conheci seu trabalho pelo site da True Love Tattoo e gostaria de conversar sobre uma tatuagem.";

    @Column(nullable = false, length = 60)  private String instagram = "truelovetattoooficial";
    @Column(length = 300) private String heroImage = "";
    @Column(length = 300) private String artistImage = "";
    @Column(nullable = false, length = 300)
    private String metaDescription =
        "True Love Tattoo — tatuagens realistas por Rafael em Itaquera, São Paulo. Atendimento com hora marcada.";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getHeroPhrase() { return heroPhrase; }
    public void setHeroPhrase(String heroPhrase) { this.heroPhrase = heroPhrase; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getAttendance() { return attendance; }
    public void setAttendance(String attendance) { this.attendance = attendance; }
    public String getAboutTitle() { return aboutTitle; }
    public void setAboutTitle(String aboutTitle) { this.aboutTitle = aboutTitle; }
    public String getAboutText() { return aboutText; }
    public void setAboutText(String aboutText) { this.aboutText = aboutText; }
    public String getWhatsapp() { return whatsapp; }
    public void setWhatsapp(String whatsapp) { this.whatsapp = whatsapp; }
    public String getWhatsappMessage() { return whatsappMessage; }
    public void setWhatsappMessage(String whatsappMessage) { this.whatsappMessage = whatsappMessage; }
    public String getInstagram() { return instagram; }
    public void setInstagram(String instagram) { this.instagram = instagram; }
    public String getHeroImage() { return heroImage; }
    public void setHeroImage(String heroImage) { this.heroImage = heroImage; }
    public String getArtistImage() { return artistImage; }
    public void setArtistImage(String artistImage) { this.artistImage = artistImage; }
    public String getMetaDescription() { return metaDescription; }
    public void setMetaDescription(String metaDescription) { this.metaDescription = metaDescription; }
}
