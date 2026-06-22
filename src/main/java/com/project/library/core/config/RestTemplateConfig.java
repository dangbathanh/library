package com.project.library.core.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class RestTemplateConfig {

    @Value("${app.google-books.connect-timeout-seconds}")
    private int connectTimeout;

    @Value("${app.google-books.read-timeout-seconds}")
    private int readTimeout;

    private final ClientHttpRequestFactoryBuilder<?> clientHttpRequestFactoryBuilder;

    @Bean
    public RestTemplate googleBookRestTemplate(RestTemplateBuilder builder) {
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(connectTimeout))
                .withReadTimeout(Duration.ofSeconds(readTimeout));
        return builder
                .requestFactory(() -> clientHttpRequestFactoryBuilder.build(settings))
                .build();
    }
}
