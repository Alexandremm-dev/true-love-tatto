# True Love Tattoo — Java (Spring Boot) — Estilo Dark Premium

Site e painel administrativo em Java, com o tema Dark Premium: preto profundo,
dourado metálico, lettering ornamentado, brilho dourado e vinheta nas fotos,
faixa de miniaturas na base da tela inicial e botão flutuante circular.

## Requisitos
- Java 21
- Maven 3.9+
- (Opcional) PostgreSQL 14+ para produção

## Como rodar
```bash
mvn spring-boot:run
```
- Site: http://localhost:8080
- Painel: http://localhost:8080/admin
- Login padrão: usuário `rafael`, senha definida em `ADMIN_PASSWORD` (padrão `troque-esta-senha`)

Sem configurar nada, o projeto usa um banco H2 em arquivo (`./data/truelove`), então
ele já sobe pronto para testar. As fotos ficam em `./data/uploads`.

## Variáveis de ambiente
| Variável | Para que serve |
|---|---|
| `PORT` | porta do servidor (padrão 8080) |
| `DB_URL` | endereço do banco. Ex.: `jdbc:postgresql://localhost:5432/truelove` |
| `DB_USER` / `DB_PASS` | credenciais do banco |
| `UPLOADS_DIR` | pasta das fotos enviadas |
| `ADMIN_USER` | usuário do painel |
| `ADMIN_PASSWORD` | senha em texto puro (o app converte em BCrypt ao subir) |
| `ADMIN_PASSWORD_HASH` | alternativa: hash BCrypt pronto, evita guardar a senha no ambiente |
| `APP_SECURE_COOKIES` | `true` em produção com HTTPS (cookie só trafega em conexão segura) |

Para gerar o hash da senha:
```bash
mvn -q exec:java -Dexec.mainClass=com.truelovetattoo.tools.HashPassword -Dexec.args="SuaSenhaForte"
```
Ou, mais simples, deixe o `ADMIN_PASSWORD` e copie o hash impresso no log de inicialização.

## Antes de publicar
1. Troque o WhatsApp fictício (`5511900000000`) no painel → "Textos e contatos".
2. Envie as fotos reais: foto de destaque, foto do artista e o portfólio.
3. Use PostgreSQL e defina `DB_URL`, `DB_USER`, `DB_PASS`.
4. Ative `APP_SECURE_COOKIES=true` e publique atrás de HTTPS.
5. Ajuste `UPLOADS_DIR` para uma pasta persistente (volume), para as fotos não se perderem.

## Estrutura
```
src/main/java/com/truelovetattoo/
├── TrueLoveTattooApplication.java   ponto de entrada
├── config/       AppProperties, SecurityConfig (login do painel)
├── domain/       SiteContent, PortfolioItem, Review
├── repository/   acesso ao banco (Spring Data JPA)
├── service/      ContentService, PortfolioService, ReviewService, ImageStorageService
└── web/          controladores do site, da API e do painel
src/main/resources/
├── application.yml
├── static/       index.html, css, js e assets do painel
└── templates/admin/  login.html e painel.html (Thymeleaf)
```

## O que o painel permite
- Editar todos os textos e contatos.
- Trocar a foto de destaque e a foto do artista.
- Adicionar, substituir e remover tatuagens do portfólio, por categoria.
- Aprovar, ocultar e excluir avaliações (só as aprovadas aparecem no site).

Tudo funciona no celular, inclusive o envio de fotos pela câmera ou galeria.
