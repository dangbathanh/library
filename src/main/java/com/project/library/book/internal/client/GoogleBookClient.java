package com.project.library.book.internal.client;

import com.project.library.book.api.googlebookdto.GoogleBookApiResult;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GoogleBookClient {

    private final RestTemplate googleBookRestTemplate;

    @Value("${app.google-books.url}")
    private String apiUrl;

    @Value("${google-books-api-key}")
    private String apiKey;

    @PostConstruct
    public void validateConfig() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "CRITICAL ERROR: Thiếu Google Books API Key hoặc Key chưa hợp lệ trong file application.yml!"
            );
        }
    }

    public Optional<GoogleBookApiResult.GoogleBookItem> fetchBookByIsbn(String isbn) {
        String url = UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("q", "isbn:" + isbn)
                .queryParam("key", apiKey)
                .toUriString();

        try {
            GoogleBookApiResult response = googleBookRestTemplate.getForObject(url, GoogleBookApiResult.class);

            if (response == null || response.items() == null || response.items().isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(response.items().getFirst());
        } catch (Exception e) {
            System.err.println("Lỗi khi gọi Google Books API: " + e.getMessage());
            return Optional.empty();
        }
    }
}
