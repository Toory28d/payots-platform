package kz.payouts.contracts.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Аналог middleware.AdminOnly(): пропускает запрос дальше только если
 * у хэндлера есть аннотация @RequireAdmin и текущий пользователь — admin с company_id.
 * Должен выполняться ПОСЛЕ AuthInterceptor.
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean requiresAdmin = handlerMethod.hasMethodAnnotation(RequireAdmin.class)
                || handlerMethod.getBeanType().isAnnotationPresent(RequireAdmin.class);

        if (!requiresAdmin) {
            return true;
        }

        UserInfo user = AuthContext.getOrNull();
        if (user == null) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Unauthorized");
            return false;
        }
        if (!user.isAdmin()) {
            writeError(response, HttpStatus.FORBIDDEN, "Admin access required");
            return false;
        }
        if (user.companyId() == null) {
            writeError(response, HttpStatus.BAD_REQUEST, "User is not associated with a company");
            return false;
        }
        return true;
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
