package kz.payouts.contracts.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient authRestClient(RestClient.Builder builder, AppProperties appProperties) {
        return builder
                .baseUrl(appProperties.authServiceUrl())
                .build();
    }
}
