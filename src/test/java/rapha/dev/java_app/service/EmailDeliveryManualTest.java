package rapha.dev.java_app.service;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class EmailDeliveryManualTest {

    @Autowired
    private EmailService emailService;

    @DynamicPropertySource
    static void gmailSmtpFromEnv(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> env("SMTP_HOST", "smtp.gmail.com"));
        registry.add("spring.mail.port", () -> env("SMTP_PORT", "587"));
        registry.add("spring.mail.username", () -> env("SMTP_EMAIL", ""));
        registry.add("spring.mail.password", () -> env("SMTP_PASSWORD", ""));
        registry.add("spring.mail.properties.mail.smtp.auth", () -> "true");
        registry.add("spring.mail.properties.mail.smtp.starttls.enable", () -> "true");
        registry.add("spring.mail.properties.mail.smtp.starttls.required", () -> "true");
        registry.add("app.mail.from-email", () -> env("SMTP_EMAIL", ""));
        registry.add("app.mail.from-name", () -> env("SMTP_FROM_NAME", "WASAC & REG Billing"));
    }

    @Test
    @Disabled("Manual SMTP test — enable locally to send a real email")
    void sendVerificationEmailToRaphy() {
        emailService.sendEmailVerificationOtp("raphyboy159@gmail.com", "482916", 10);
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value != null && !value.isBlank() ? value : fallback;
    }
}
