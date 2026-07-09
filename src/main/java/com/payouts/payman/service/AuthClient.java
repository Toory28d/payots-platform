package com.payouts.payman.service;

import com.payouts.payman.dto.UserInfo;
import com.payouts.payman.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(@Value("${auth.service.url}") String authServiceUrl) {
        this.restClient = RestClient.builder().baseUrl(authServiceUrl).build();
    }

    public UserInfo getCurrentUser(String bearerToken) {
        try {
            ResponseEntity<UserInfo> response = restClient.get()
                    .uri("/api/auth/me/")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .toEntity(UserInfo.class);

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw ApiException.unauthorized("Invalid or expired token");
            }
            return response.getBody();
        } catch (HttpClientErrorException ex) {
            throw ApiException.unauthorized("Invalid or expired token");
        } catch (ResourceAccessException ex) {
            throw ApiException.serviceUnavailable("Auth service unavailable");
        }
    }
}
