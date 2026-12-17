package com.truelovetattoo.service;

import com.truelovetattoo.domain.SiteContent;
import com.truelovetattoo.repository.SiteContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Leitura e gravação do conteúdo editável do site. */
@Service
public class ContentService {

    private final SiteContentRepository repository;

    public ContentService(SiteContentRepository repository) {
        this.repository = repository;
    }

    /** Devolve o conteúdo, criando a linha padrão na primeira execução. */
    @Transactional
    public SiteContent get() {
        return repository.findById(1L).orElseGet(() -> repository.save(new SiteContent()));
    }

    @Transactional
    public SiteContent save(SiteContent incoming) {
        SiteContent current = get();
        current.setBrand(limit(incoming.getBrand(), 60));
        current.setArtistName(limit(incoming.getArtistName(), 60));
        current.setSpecialty(limit(incoming.getSpecialty(), 60));
        current.setHeroPhrase(limit(incoming.getHeroPhrase(), 120));
        current.setLocation(limit(incoming.getLocation(), 120));
        current.setAttendance(limit(incoming.getAttendance(), 120));
        current.setAboutTitle(limit(incoming.getAboutTitle(), 120));
        current.setAboutText(limit(incoming.getAboutText(), 2000));
        current.setWhatsapp(onlyDigits(incoming.getWhatsapp()));
        current.setWhatsappMessage(limit(incoming.getWhatsappMessage(), 400));
        current.setInstagram(limit(incoming.getInstagram(), 60));
        current.setMetaDescription(limit(incoming.getMetaDescription(), 300));
        return repository.save(current);
    }

    @Transactional
    public void setImage(String key, String url) {
        SiteContent current = get();
        if ("hero".equals(key)) current.setHeroImage(url);
        else if ("artist".equals(key)) current.setArtistImage(url);
        else throw new IllegalArgumentException("Foto inválida: " + key);
        repository.save(current);
    }

    private static String onlyDigits(String value) {
        String digits = value == null ? "" : value.replaceAll("\\D", "");
        return digits.length() > 20 ? digits.substring(0, 20) : digits;
    }

    private static String limit(String value, int max) {
        String v = value == null ? "" : value.trim();
        return v.length() > max ? v.substring(0, max) : v;
    }
}
