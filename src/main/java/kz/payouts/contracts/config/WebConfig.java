package kz.payouts.contracts.config;

import kz.payouts.contracts.security.AdminInterceptor;
import kz.payouts.contracts.security.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RestClient authRestClient;

    public WebConfig(RestClient authRestClient) {
        this.authRestClient = authRestClient;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Порядок важен: сначала Auth (проверка токена + подгрузка пользователя),
        // затем Admin (проверка роли для помеченных @RequireAdmin хэндлеров).
        registry.addInterceptor(new AuthInterceptor(authRestClient))
                .addPathPatterns("/api/contracts/**");
        registry.addInterceptor(new AdminInterceptor())
                .addPathPatterns("/api/contracts/**");
    }
}
