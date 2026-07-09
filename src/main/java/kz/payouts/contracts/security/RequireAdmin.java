package kz.payouts.contracts.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Помечает маршруты, доступные только роли admin (аналог middleware.AdminOnly()
 * в Go-роутере, где он подключался как отдельная middleware на конкретных группах).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface RequireAdmin {
}
