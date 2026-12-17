package com.truelovetattoo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração da aplicação. Todos os valores vêm de application.yml e podem ser
 * sobrescritos por variáveis de ambiente. Nenhuma credencial fica no código.
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String uploadsDir = "./data/uploads";
    private String adminUser = "rafael";
    private String adminPassword = "";
    private String adminPasswordHash = "";
    private boolean secureCookies = false;

    public String getUploadsDir() { return uploadsDir; }
    public void setUploadsDir(String uploadsDir) { this.uploadsDir = uploadsDir; }

    public String getAdminUser() { return adminUser; }
    public void setAdminUser(String adminUser) { this.adminUser = adminUser; }

    public String getAdminPassword() { return adminPassword; }
    public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }

    public String getAdminPasswordHash() { return adminPasswordHash; }
    public void setAdminPasswordHash(String adminPasswordHash) { this.adminPasswordHash = adminPasswordHash; }

    public boolean isSecureCookies() { return secureCookies; }
    public void setSecureCookies(boolean secureCookies) { this.secureCookies = secureCookies; }
}
