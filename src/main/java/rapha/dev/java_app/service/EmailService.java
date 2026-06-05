package rapha.dev.java_app.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import rapha.dev.java_app.config.MailProperties;
import rapha.dev.java_app.exception.BusinessRuleException;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;
    private final EmailTemplateService emailTemplateService;

    public void sendEmailVerificationOtp(String toEmail, String otp, int expiryMinutes) {
        String html = emailTemplateService.verifyEmailOtp(toEmail, otp, expiryMinutes);
        sendHtmlEmail(toEmail, "Verify your email — WASAC & REG", html);
    }

    public void sendPasswordResetOtp(String toEmail, String otp, int expiryMinutes) {
        String html = emailTemplateService.passwordResetOtp(toEmail, otp, expiryMinutes);
        sendHtmlEmail(toEmail, "Reset your password — WASAC & REG", html);
    }

    public void sendAdminCredentials(String toEmail, String temporaryPassword, String role) {
        String html = emailTemplateService.adminCredentials(toEmail, temporaryPassword, role);
        sendHtmlEmail(toEmail, "Your WASAC & REG account credentials", html);
    }

    @Async
    public void sendPasswordResetSuccess(String toEmail, String firstName) {
        String html = emailTemplateService.passwordResetSuccess(firstName);
        sendHtmlEmail(toEmail, "Password reset successful — WASAC & REG", html);
    }

    @Async
    public void sendBillGeneratedEmail(
            String toEmail,
            String customerName,
            String billingPeriod,
            String amountFrw,
            String billReference
    ) {
        String html = emailTemplateService.billGenerated(customerName, billingPeriod, amountFrw, billReference);
        sendBillingEmailSafely(toEmail, "Utility Bill Generated — WASAC & REG", html);
    }

    @Async
    public void sendPaymentReceivedEmail(String toEmail, String customerName, String amountFrw, String billReference) {
        String html = emailTemplateService.paymentReceived(customerName, amountFrw, billReference);
        sendBillingEmailSafely(toEmail, "Payment Received — WASAC & REG", html);
    }

    @Async
    public void sendPaymentCompleteEmail(String toEmail, String customerName, String billingPeriod, String amountFrw) {
        String html = emailTemplateService.paymentComplete(customerName, billingPeriod, amountFrw);
        sendBillingEmailSafely(toEmail, "Payment Complete — WASAC & REG", html);
    }

    @Async
    public void sendBillOverdueEmail(
            String toEmail,
            String customerName,
            String billReference,
            String dueDate,
            String outstandingFrw
    ) {
        String html = emailTemplateService.billOverdue(customerName, billReference, dueDate, outstandingFrw);
        sendBillingEmailSafely(toEmail, "Bill Overdue — WASAC & REG", html);
    }

    private void sendBillingEmailSafely(String toEmail, String subject, String htmlBody) {
        try {
            sendHtmlEmail(toEmail, subject, htmlBody);
        } catch (Exception e) {
            log.error("Billing email failed for {} (subject: {})", toEmail, subject, e);
        }
    }

    private void sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailProperties.getFromEmail(), mailProperties.getFromName());
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent to {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}", toEmail, e);
            throw new BusinessRuleException("Failed to send email. Please try again later.");
        } catch (Exception e) {
            log.error("Unexpected email error for {}", toEmail, e);
            throw new BusinessRuleException("Failed to send email. Please try again later.");
        }
    }
}
