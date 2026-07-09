package com.payouts.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Аналог send_verification_email() из services/auth_service.py.
 * ЗАГЛУШКА: в реальном проекте здесь будет отправка через SMTP.
 * Пока что просто логируем код, как в Python-версии.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    public void sendVerificationEmail(String email, String code) {
        log.info("""

                ==================================================
                ПИСЬМО ОТПРАВЛЕНО НА {}
                ВАШ КОД ДЛЯ ПОДТВЕРЖДЕНИЯ: {}
                ==================================================
                """, email, code);
    }

    public void sendPasswordResetEmail(String email, String code) {
        log.info("""

                **************************************************
                ЗАПРОС НА СБРОС ПАРОЛЯ ДЛЯ {}
                КОД ВОССТАНОВЛЕНИЯ: {}
                **************************************************
                """, email, code);
    }
}
