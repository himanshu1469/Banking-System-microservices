package com.personal.bankingsystem.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class GatewayConfigProd {

    @Bean
    public RouteLocator prodRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("account-service", r -> r
                        .path("/api/accounts/**")
                        .filters(f -> f.rewritePath("/api/accounts/(?<segment>.*)", "/${segment}"))
                        .uri("lb://account-service"))
                .build();
    }
}
