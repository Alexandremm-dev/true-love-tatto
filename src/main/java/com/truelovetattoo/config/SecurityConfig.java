package com.truelovetattoo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.http.HttpStatus;

/**
 * Segurança: a área administrativa exige login; o site público fica aberto.
 * A senha nunca é gravada em texto puro — sempre em hash BCrypt.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(AppProperties props, PasswordEncoder encoder) {
        String hash = props.getAdminPasswordHash();
        if (hash == null || hash.isBlank()) {
            // Gera o hash em memória a partir da senha em variável de ambiente.
            hash = encoder.encode(props.getAdminPassword());
        }
        UserDetails admin = User.withUsername(props.getAdminUser())
                .password(hash)
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AppProperties props) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // API usada por um painel próprio, com sessão SameSite
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/uploads/**",
                                 "/favicon.ico", "/robots.txt", "/sitemap.xml").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/content", "/api/portfolio", "/api/reviews").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/reviews").permitAll()
                .requestMatchers("/admin/login", "/admin-assets/**").permitAll()
                .requestMatchers("/api/admin/login").permitAll()
                .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginPage("/admin/login")
                .loginProcessingUrl("/api/admin/login")
                .usernameParameter("user")
                .passwordParameter("pass")
                .successHandler((req, res, a) -> res.setStatus(200))
                .failureHandler((req, res, e) -> {
                    res.setStatus(401);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"error\":\"Usuário ou senha inválidos.\"}");
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/api/admin/logout")
                .logoutSuccessHandler((req, res, a) -> res.setStatus(200))
                .deleteCookies("JSESSIONID")
            )
            .exceptionHandling(ex -> ex
                // API: 401 em JSON. Páginas: redireciona para o login.
                .defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        new AntPathRequestMatcher("/api/**"))
                .authenticationEntryPoint((req, res, e) -> res.sendRedirect("/admin/login"))
            )
            .sessionManagement(s -> s.sessionFixation(f -> f.migrateSession()));

        if (props.isSecureCookies()) {
            http.requiresChannel(c -> c.anyRequest().requiresSecure());
        }
        return http.build();
    }
}
