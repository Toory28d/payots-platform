package kz.payouts.contracts.security;

import kz.payouts.contracts.exception.ApiException;
import org.springframework.http.HttpStatus;


public final class AuthContext {

    private static final ThreadLocal<UserInfo> CURRENT_USER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(UserInfo user) {
        CURRENT_USER.set(user);
    }

    public static UserInfo getOrNull() {
        return CURRENT_USER.get();
    }

    /**
     * Аналог middleware.GetUser(c) — бросает 401, если пользователь не найден в контексте.
     */
    public static UserInfo require() {
        UserInfo user = CURRENT_USER.get();
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return user;
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
