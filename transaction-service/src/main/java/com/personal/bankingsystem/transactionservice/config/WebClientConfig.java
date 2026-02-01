package com.personal.bankingsystem.transactionservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${app.account-service.base-url:http://localhost:8082}")
    private String accountServiceBaseUrl;

    @Bean
    public WebClient accountServiceWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl(accountServiceBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json")
                .build();
    }
}
