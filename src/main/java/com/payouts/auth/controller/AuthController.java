package com.payouts.auth.controller;

import com.payouts.auth.dto.*;
import com.payouts.auth.model.User;
import com.payouts.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerCompany(@Valid @RequestBody CompanyRegisterRequest request) {
        authService.registerCompany(request);
    }

    @PostMapping("/register-contractor/")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiMessageResponse registerContractor(@Valid @RequestBody ContractorRegisterRequest request) {
        return authService.registerContractor(request);
    }

    @PostMapping("/login/")
    public TokenResponse login(@Valid @RequestBody UserLoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me/")
    public UserResponse getMe(@AuthenticationPrincipal User currentUser) {
        return UserResponse.from(currentUser);
    }

    @PostMapping("/verify-email/")
    public ApiMessageResponse verifyEmail(@Valid @RequestBody EmailVerificationRequest request) {
        return authService.verifyEmail(request);
    }

    @PostMapping("/forgot-password/")
    public ApiMessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password/")
    public ApiMessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}
