package com.payouts.submission.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a controller method parameter to be resolved as the authenticated
 * UserInfo, fetched from auth-service using the request's Bearer token.
 * Mirrors FastAPI's `user: UserInfo = Depends(get_current_user)`.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface CurrentUser {
}
