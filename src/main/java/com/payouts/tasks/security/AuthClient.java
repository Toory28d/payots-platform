package com.payouts.tasks.security;

import com.payouts.tasks.dto.UserInfo;
import com.payouts.tasks.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

@Component
public class AuthClient {

    private final RestTemplate restTemplate;
    private final String authServiceUrl;

    public AuthClient(RestTemplate restTemplate,
                       @Value("${auth.service.url}") String authServiceUrl) {
        this.restTemplate = restTemplate;
        this.authServiceUrl = authServiceUrl;
    }

    public UserInfo getCurrentUser(String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            var response = restTemplate.exchange(
                    authServiceUrl + "/api/auth/me/",
                    HttpMethod.GET,
                    entity,
                    UserInfo.class
            );
            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw ApiException.unauthorized("Invalid or expired token");
            }
            return response.getBody();
        } catch (RestClientResponseException ex) {
            throw ApiException.unauthorized("Invalid or expired token");
        } catch (ResourceAccessException ex) {
            throw ApiException.serviceUnavailable("Auth service unavailable");
        }
    }
}
