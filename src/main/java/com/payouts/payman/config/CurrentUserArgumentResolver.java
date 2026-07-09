package com.payouts.payman.config;

import com.payouts.payman.dto.UserInfo;
import com.payouts.payman.exception.ApiException;
import com.payouts.payman.service.AuthClient;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final AuthClient authClient;

    public CurrentUserArgumentResolver(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && parameter.getParameterType().equals(UserInfo.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                   NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        String header = request != null ? request.getHeader(HttpHeaders.AUTHORIZATION) : null;

        if (header == null || !header.startsWith("Bearer ")) {
            throw ApiException.unauthorized("Not authenticated");
        }

        String token = header.substring("Bearer ".length());
        return authClient.getCurrentUser(token);
    }
}
