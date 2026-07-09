package com.payouts.auth.service;

import com.payouts.auth.dto.*;
import com.payouts.auth.exception.ApiException;
import com.payouts.auth.model.Company;
import com.payouts.auth.model.User;
import com.payouts.auth.model.VerificationCode;
import com.payouts.auth.repository.CompanyRepository;
import com.payouts.auth.repository.UserRepository;
import com.payouts.auth.repository.VerificationCodeRepository;
import com.payouts.auth.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * Аналог services/auth_service.py — регистрация компании/контрактора,
 * логин, email-верификация, forgot/reset password.
 */
@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long VERIFICATION_CODE_TTL_MINUTES = 5;

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            VerificationCodeRepository verificationCodeRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.verificationCodeRepository = verificationCodeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    @Transactional
    public void registerCompany(CompanyRegisterRequest data) {
        if (userRepository.findByUsername(data.username()).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username already exists");
        }
        if (companyRepository.findByBin(data.bin()).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Company with this BIN already exists");
        }

        String normalizedEmail = data.email().toLowerCase();

        Company company = new Company(data.companyName(), data.bin(), data.requisites());
        companyRepository.save(company);

        User admin = new User();
        admin.setUsername(data.username());
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(data.password()));
        admin.setActive(false);
        admin.setRole("admin");
        admin.setStaff(true);
        admin.setCompany(company);
        userRepository.save(admin);

        issueAndSendVerificationCode(normalizedEmail);
    }

    @Transactional
    public ApiMessageResponse registerContractor(ContractorRegisterRequest data) {
        String normalizedEmail = data.email().toLowerCase();

        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Пользователь с таким email уже существует");
        }

        User contractor = new User();
        contractor.setUsername(data.username());
        contractor.setEmail(normalizedEmail);
        contractor.setPasswordHash(passwordEncoder.encode(data.password()));
        contractor.setActive(false); // блокируем до ввода кода верификации
        contractor.setRole("contractor");
        contractor.setSelfEmployed(Boolean.TRUE.equals(data.isSelfEmployed()));
        userRepository.save(contractor);

        issueAndSendVerificationCode(normalizedEmail);

        return new ApiMessageResponse("success", "Регистрация успешна. Код подтверждения отправлен на почту");
    }

    @Transactional
    public TokenResponse login(UserLoginRequest data) {
        String normalizedEmail = data.email().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);

        if (user == null || !passwordEncoder.matches(data.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Пожалуйста, подтвердите ваш email перед входом в систему");
        }

        user.setLastLogin(OffsetDateTime.now());
        userRepository.save(user);

        return jwtService.createTokens(user.getId());
    }

    @Transactional
    public ApiMessageResponse verifyEmail(EmailVerificationRequest data) {
        VerificationCode vCode = verificationCodeRepository
                .findByEmailAndCode(data.email(), data.code())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Неверный код верификации"));

        if (LocalDateTime.now().isAfter(vCode.getExpiresAt())) {
            verificationCodeRepository.delete(vCode);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Срок действия кода истек");
        }

        User user = userRepository.findByEmail(data.email())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        user.setActive(true);
        userRepository.save(user);

        verificationCodeRepository.delete(vCode);

        return new ApiMessageResponse("success", "Email успешно подтвержден");
    }

    @Transactional
    public ApiMessageResponse forgotPassword(ForgotPasswordRequest data) {
        String normalizedEmail = data.email().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);

        // Безопасность: если пользователя нет, всё равно возвращаем успех,
        // чтобы нельзя было сканировать базу на наличие email.
        if (user == null) {
            return new ApiMessageResponse("success", "Если email существует, код восстановления отправлен");
        }

        String code = generateRandomCode();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(VERIFICATION_CODE_TTL_MINUTES);
        verificationCodeRepository.save(new VerificationCode(normalizedEmail, code, expiresAt));

        emailService.sendPasswordResetEmail(normalizedEmail, code);

        return new ApiMessageResponse("success", "Код восстановления отправлен на почту");
    }

    @Transactional
    public ApiMessageResponse resetPassword(ResetPasswordRequest data) {
        String normalizedEmail = data.email().toLowerCase();

        VerificationCode vCode = verificationCodeRepository
                .findByEmailAndCode(normalizedEmail, data.code())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Неверный код восстановления"));

        if (LocalDateTime.now().isAfter(vCode.getExpiresAt())) {
            verificationCodeRepository.delete(vCode);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Срок действия кода истек");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        user.setPasswordHash(passwordEncoder.encode(data.newPassword()));
        userRepository.save(user);

        verificationCodeRepository.delete(vCode);

        return new ApiMessageResponse("success", "Пароль успешно изменен");
    }

    private void issueAndSendVerificationCode(String normalizedEmail) {
        String code = generateRandomCode();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(VERIFICATION_CODE_TTL_MINUTES);
        verificationCodeRepository.save(new VerificationCode(normalizedEmail, code, expiresAt));
        emailService.sendVerificationEmail(normalizedEmail, code);
    }

    private String generateRandomCode() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
