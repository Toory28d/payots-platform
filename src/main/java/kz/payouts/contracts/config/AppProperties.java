package kz.payouts.contracts.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String authServiceUrl, Cors cors) {

    public record Cors(String allowedOrigins) {
        public List<String> originsList() {
            return List.of(allowedOrigins.split(","));
        }
    }
}
