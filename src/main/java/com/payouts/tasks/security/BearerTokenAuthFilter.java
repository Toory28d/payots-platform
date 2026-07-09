package com.payouts.tasks.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payouts.tasks.exception.ApiException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

public class BearerTokenAuthFilter extends OncePerRequestFilter {

    private final AuthClient authClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BearerTokenAuthFilter(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "/health".equals(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            writeError(response, 403, "Not authenticated");
            return;
        }

        String token = header.substring("Bearer ".length());

        try {
            var userInfo = authClient.getCurrentUser(token);
            SecurityContextHolder.getContext().setAuthentication(new UserAuthenticationToken(userInfo));
            filterChain.doFilter(request, response);
        } catch (ApiException ex) {
            writeError(response, ex.getStatus().value(), ex.getMessage());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void writeError(HttpServletResponse response, int status, String detail) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Map.of("detail", detail)));
    }
}
