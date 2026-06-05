package rapha.dev.java_app.service;

import org.springframework.stereotype.Component;

@Component
public class EmailTemplateService {

    private static final String BRAND_NAME = "WASAC & REG";
    private static final String TEXT_PRIMARY = "#1F2937";
    private static final String TEXT_MUTED = "#6B7280";
    private static final String LINK_COLOR = "#2563EB";
    private static final String BORDER_COLOR = "#E5E7EB";

    public String verifyEmailOtp(String email, String otp, int expiryMinutes) {
        return otpTemplate(
                "Verify your email",
                """
                        We need to verify your email address <a href="mailto:%s" style="color:%s;text-decoration:none;">%s</a> before you can access your account. Enter the code below in your open browser window.
                        """.formatted(email, LINK_COLOR, email),
                otp,
                expiryMinutes,
                "If you didn't sign up for %s, you can safely ignore this email. Someone else might have typed your email address by mistake."
                        .formatted(BRAND_NAME)
        );
    }

    public String passwordResetOtp(String email, String otp, int expiryMinutes) {
        return otpTemplate(
                "Reset your password",
                """
                        We received a request to reset the password for <a href="mailto:%s" style="color:%s;text-decoration:none;">%s</a>. Enter the code below to continue.
                        """.formatted(email, LINK_COLOR, email),
                otp,
                expiryMinutes,
                "If you didn't request a password reset for %s, you can safely ignore this email."
                        .formatted(BRAND_NAME)
        );
    }

    public String adminCredentials(String email, String temporaryPassword, String role) {
        String body = """
                <p style="margin:0 0 20px;font-size:15px;line-height:1.6;color:%s;">
                  Your %s account has been created. Use the credentials below to sign in for the first time.
                </p>
                <table width="100%%" cellpadding="0" cellspacing="0" style="margin:0 0 24px;border:1px solid %s;border-radius:8px;">
                  <tr>
                    <td style="padding:14px 16px;border-bottom:1px solid %s;font-size:13px;color:%s;">Email</td>
                    <td style="padding:14px 16px;border-bottom:1px solid %s;font-size:14px;color:%s;font-weight:600;">%s</td>
                  </tr>
                  <tr>
                    <td style="padding:14px 16px;border-bottom:1px solid %s;font-size:13px;color:%s;">Temporary password</td>
                    <td style="padding:14px 16px;border-bottom:1px solid %s;font-size:14px;color:%s;font-weight:600;">%s</td>
                  </tr>
                  <tr>
                    <td style="padding:14px 16px;font-size:13px;color:%s;">Role</td>
                    <td style="padding:14px 16px;font-size:14px;color:%s;font-weight:600;">%s</td>
                  </tr>
                </table>
                <p style="margin:0 0 16px;font-size:14px;line-height:1.6;color:%s;">
                  You will be required to change your password immediately after your first login.
                </p>
                """.formatted(
                TEXT_PRIMARY, BRAND_NAME,
                BORDER_COLOR, BORDER_COLOR, TEXT_MUTED, BORDER_COLOR, TEXT_PRIMARY, email,
                BORDER_COLOR, TEXT_MUTED, BORDER_COLOR, TEXT_PRIMARY, temporaryPassword,
                TEXT_MUTED, TEXT_PRIMARY, role,
                TEXT_MUTED
        );

        return wrap("Your account credentials", body,
                "Keep this email private and delete it after changing your password.");
    }

    public String passwordResetSuccess(String firstName) {
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Hi <strong>%s</strong>,
                </p>
                <p style="margin:0;font-size:15px;line-height:1.6;color:%s;">
                  Your password has been successfully reset. You can now sign in with your new password.
                </p>
                """.formatted(TEXT_PRIMARY, firstName, TEXT_PRIMARY);

        return wrap("Password reset successful", body,
                "If you did not make this change, contact support immediately.");
    }

    public String billGenerated(String customerName, String billingPeriod, String amountFrw, String billReference) {
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Dear <strong>%s</strong>,
                </p>
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Your <strong>%s</strong> utility bill of <strong>%s FRW</strong> has been generated.
                  Reference: <strong>%s</strong>.
                </p>
                <p style="margin:0;font-size:14px;line-height:1.6;color:%s;">
                  Thank you for using our services.
                </p>
                """.formatted(TEXT_PRIMARY, customerName, TEXT_PRIMARY, billingPeriod, amountFrw, billReference, TEXT_MUTED);

        return wrap("Utility bill generated", body, null);
    }

    public String paymentReceived(String customerName, String amountFrw, String billReference) {
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Dear <strong>%s</strong>,
                </p>
                <p style="margin:0;font-size:15px;line-height:1.6;color:%s;">
                  A payment of <strong>%s FRW</strong> has been received for bill <strong>%s</strong>.
                </p>
                """.formatted(TEXT_PRIMARY, customerName, TEXT_PRIMARY, amountFrw, billReference);

        return wrap("Payment received", body, null);
    }

    public String paymentComplete(String customerName, String billingPeriod, String amountFrw) {
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Dear <strong>%s</strong>,
                </p>
                <p style="margin:0;font-size:15px;line-height:1.6;color:%s;">
                  Your payment for the <strong>%s</strong> utility bill of <strong>%s FRW</strong> has been received in full.
                  Your account is now settled.
                </p>
                <p style="margin:16px 0 0;font-size:14px;line-height:1.6;color:%s;">
                  Thank you for using our services.
                </p>
                """.formatted(TEXT_PRIMARY, customerName, TEXT_PRIMARY, billingPeriod, amountFrw, TEXT_MUTED);

        return wrap("Payment complete", body, null);
    }

    public String billOverdue(String customerName, String billReference, String dueDate, String outstandingFrw) {
        String body = """
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Dear <strong>%s</strong>,
                </p>
                <p style="margin:0 0 16px;font-size:15px;line-height:1.6;color:%s;">
                  Your utility bill <strong>%s</strong> was due on <strong>%s</strong> and remains unpaid.
                  A penalty has been applied where applicable.
                </p>
                <p style="margin:0;font-size:15px;line-height:1.6;color:%s;">
                  Outstanding balance: <strong>%s FRW</strong>. Please settle your account promptly.
                </p>
                """.formatted(TEXT_PRIMARY, customerName, TEXT_PRIMARY, billReference, dueDate, TEXT_PRIMARY, outstandingFrw);

        return wrap("Bill overdue", body, null);
    }

    private String otpTemplate(String title, String introHtml, String otp, int expiryMinutes, String disclaimer) {
        String body = """
                <h1 style="margin:0 0 20px;font-size:22px;font-weight:700;color:%s;">%s</h1>
                <p style="margin:0 0 28px;font-size:15px;line-height:1.6;color:%s;">%s</p>
                <p style="margin:0 0 28px;font-size:36px;font-weight:700;letter-spacing:4px;color:%s;">%s</p>
                <hr style="border:none;border-top:1px solid %s;margin:0 0 20px;">
                <p style="margin:0 0 20px;font-size:14px;line-height:1.6;color:%s;">
                  This code expires in %d minutes.
                </p>
                """.formatted(TEXT_PRIMARY, title, TEXT_PRIMARY, introHtml, TEXT_PRIMARY, otp, BORDER_COLOR, TEXT_MUTED, expiryMinutes);

        return wrap(title, body, disclaimer);
    }

    private String wrap(String subject, String bodyHtml, String disclaimer) {
        String disclaimerBlock = disclaimer == null ? "" : """
                <p style="margin:0;font-size:13px;line-height:1.6;color:%s;">%s</p>
                """.formatted(TEXT_MUTED, disclaimer);

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>%s</title></head>
                <body style="margin:0;padding:40px 16px;background:#FFFFFF;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Arial,sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0">
                    <tr>
                      <td align="center">
                        <table width="100%%" cellpadding="0" cellspacing="0" style="max-width:520px;border:1px solid %s;border-radius:8px;">
                          <tr>
                            <td style="padding:32px 32px 24px;">
                              <div style="width:36px;height:36px;border:1px solid %s;border-radius:4px;margin-bottom:28px;"></div>
                              %s
                              %s
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(subject, BORDER_COLOR, BORDER_COLOR, bodyHtml, disclaimerBlock);
    }
}
