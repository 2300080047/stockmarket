package com.stockanalyzer.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:noreply@stockanalyzer.com}")
    private String fromEmail;

    public EmailService(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(String toEmail, String resetLink) {
        String subject = "Password Reset - Stock Tick Analyzer";
        String textBody = """
                Hello,

                You requested a password reset for your Stock Tick Analyzer account.

                Click the link below to reset your password (valid for 5 minutes only):
                %s

                If you did not request this, please ignore this email.

                — Stock Tick Analyzer Team
                """.formatted(resetLink);

        String htmlBody = """
                <div style="font-family:Arial,sans-serif;max-width:520px;margin:0 auto;padding:20px;">
                  <h2 style="color:#1d4ed8;">Password Reset</h2>
                  <p>Hello,</p>
                  <p>You requested a password reset for your <strong>Stock Tick Analyzer</strong> account.</p>
                  <p style="margin:24px 0;">
                    <a href="%s" style="background:#2563eb;color:#fff;padding:12px 24px;text-decoration:none;border-radius:8px;display:inline-block;">
                      Reset Password
                    </a>
                  </p>
                  <p style="color:#64748b;font-size:13px;">This link expires in <strong>5 minutes</strong>.</p>
                  <p style="color:#64748b;font-size:13px;">If you did not request this, please ignore this email.</p>
                </div>
                """.formatted(resetLink);

        if (mailEnabled && mailSender != null) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setFrom(fromEmail);
                helper.setTo(toEmail);
                helper.setSubject(subject);
                helper.setText(textBody, htmlBody);
                mailSender.send(message);
                log.info("Password reset email sent to {}", toEmail);
                return;
            } catch (Exception ex) {
                log.error("Failed to send password reset email to {}: {}", toEmail, ex.getMessage());
                log.warn("Falling back to console log for reset link");
            }
        }

        logResetLinkToConsole(toEmail, resetLink);
    }

    private void logResetLinkToConsole(String toEmail, String resetLink) {
        log.info("=== PASSWORD RESET LINK ===");
        log.info("To: {}", toEmail);
        log.info("Link: {}", resetLink);
        log.info("Expires in 5 minutes");
        log.info("===========================");
    }
}
