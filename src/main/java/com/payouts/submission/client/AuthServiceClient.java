package com.payouts.submission.client;

import com.payouts.submission.dto.UserInfo;
import com.payouts.submission.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(@Value("${auth.service.url}") String authServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(authServiceUrl)
                .build();
    }

    public UserInfo getCurrentUser(String bearerToken) {
        try {
            return restClient.get()
                    .uri("/api/auth/me/")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .onStatus(status -> status.value() != 200, (req, resp) -> {
                        throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
                    })
                    .body(UserInfo.class);
        } catch (ApiException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Auth service unavailable");
        }
    }
}
