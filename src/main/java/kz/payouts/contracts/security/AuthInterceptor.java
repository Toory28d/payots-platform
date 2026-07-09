package kz.payouts.contracts.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Аналог middleware.Auth(authServiceURL) из Go: достаёт Bearer-токен,
 * ходит в auth-сервис на GET /api/auth/me/ и кладёт UserInfo в контекст запроса.
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    private final RestClient authRestClient;

    public AuthInterceptor(RestClient authRestClient) {
        this.authRestClient = authRestClient;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String token = request.getHeader("Authorization");
        if (token == null || token.isBlank()) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Authorization header required");
            return false;
        }

        UserInfo user;
        try {
            user = authRestClient.get()
                    .uri("/api/auth/me/")
                    .header("Authorization", token)
                    .retrieve()
                    .body(UserInfo.class);
        } catch (RestClientResponseException e) {
            // auth-сервис ответил, но не 2xx -> токен невалиден/просрочен
            writeError(response, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
            return false;
        } catch (RestClientException e) {
            log.warn("Auth service call failed: {}", e.getMessage());
            writeError(response, HttpStatus.UNAUTHORIZED, "Auth service unavailable");
            return false;
        }

        if (user == null) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Invalid or expired token");
            return false;
        }

        AuthContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                 Object handler, @Nullable Exception ex) {
        AuthContext.clear();
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
