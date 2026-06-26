package com.example.api_gateway.filters;

import com.example.api_gateway.service.JwtService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class AuthenticationGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthenticationGatewayFilterFactory.Config> {

    private final JwtService jwtService;

    public AuthenticationGatewayFilterFactory(JwtService jwtService) {
        super(Config.class);
        this.jwtService = jwtService;
    }

    // 🚀 Tells Spring Cloud Gateway how to map inline or nested YAML arguments to the Config class fields
    @Override
    public List<String> shortcutFieldOrder() {
        return Arrays.asList("enabled");
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            // 🚀 1. Check if the filter is enabled via YAML properties
            if (config != null && !config.isEnabled()) {
                log.info("Authentication Filter is disabled, bypassing security check.");
                return chain.filter(exchange);
            }

            // 🚀 2. Extract Authorization Header
            String authorizationHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                log.warn("Missing or invalid Authorization header");
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            try {
                // 🚀 3. Parse Token & Extract User ID
                String token = authorizationHeader.split("Bearer ")[1];
                Long userId = jwtService.getUserFromToken(token);

                log.info("Token verified successfully. Injecting User ID: {} into headers", userId);

                // 🚀 4. Mutate the exchange to pass the header downstream
                ServerWebExchange modifiedExchange = exchange.mutate()
                        .request(exchange.getRequest().mutate().header("X-User-Id", userId.toString()).build())
                        .build();

                return chain.filter(modifiedExchange);

            } catch (Exception e) {
                log.error("JWT Token verification failed: {}", e.getMessage());
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
        };
    }

    @Data
    public static class Config {
        // Changed field name to standard 'enabled' to avoid Lombok property mapping bugs with 'isEnabled'
        private boolean enabled = true;
    }
}