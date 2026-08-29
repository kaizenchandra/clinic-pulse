package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.config.EmailProperties;
import com.synechisveltiosi.clinicpulse.exception.EmailDeliveryException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

@Slf4j
@Service
public class EmailService {
    private static final Pattern OTP_PATTERN = Pattern.compile("\\d{6}");
    private static final long MAX_VALIDITY_MINUTES = 60;

    private final JavaMailSender mailSender;
    private final EmailProperties properties;
    private final Counter sentCounter;
    private final Counter failureCounter;

    public EmailService(JavaMailSender mailSender, EmailProperties properties, MeterRegistry meterRegistry) {
        this.mailSender = Objects.requireNonNull(mailSender, "mailSender is required");
        this.properties = Objects.requireNonNull(properties, "email properties are required");
        Objects.requireNonNull(meterRegistry, "meterRegistry is required");
        this.sentCounter = meterRegistry.counter("clinicpulse.email.delivery", "type", "otp", "result", "sent");
        this.failureCounter = meterRegistry.counter("clinicpulse.email.delivery", "type", "otp", "result", "failed");
    }

    /** Sends an OTP without logging the code or full recipient address. */
    public void sendOtp(String recipient, String otp, long validMinutes) {
        String normalizedRecipient = requireRecipient(recipient);
        requireValidOtp(otp);
        if (validMinutes < 1 || validMinutes > MAX_VALIDITY_MINUTES) {
            throw new IllegalArgumentException("OTP validity must be between 1 and 60 minutes");
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
            helper.setFrom(properties.fromAddress(), properties.fromName());
            helper.setTo(normalizedRecipient);
            if (properties.replyTo() != null && !properties.replyTo().isBlank()) {
                helper.setReplyTo(properties.replyTo());
            }
            helper.setSubject(properties.otpSubject());
            helper.setText(plainText(otp, validMinutes), htmlText(otp, validMinutes));
            helper.setPriority(1);
            mailSender.send(message);
            sentCounter.increment();
            log.info("OTP email delivered to {}", mask(normalizedRecipient));
        } catch (MessagingException | UnsupportedEncodingException | MailException ex) {
            failureCounter.increment();
            log.error("OTP email delivery failed for {}: {}", mask(normalizedRecipient), ex.getClass().getSimpleName());
            throw new EmailDeliveryException("Verification email could not be delivered", ex);
        }
    }

    private String plainText(String otp, long validMinutes) {
        return """
                Your Clinic Pulse verification code is: %s

                This code expires in %d minutes. Do not share it with anyone.
                If you did not request this code, you can safely ignore this email.
                """.formatted(otp, validMinutes);
    }

    private String htmlText(String otp, long validMinutes) {
        return """
                <!doctype html><html lang="en"><body style="font-family:Arial,sans-serif;color:#172033">
                <h2>Verify your Clinic Pulse account</h2><p>Use this verification code:</p>
                <p style="font-size:28px;font-weight:700;letter-spacing:6px">%s</p>
                <p>This code expires in %d minutes. Do not share it with anyone.</p>
                <p>If you did not request this code, you can safely ignore this email.</p>
                </body></html>
                """.formatted(otp, validMinutes);
    }

    private String requireRecipient(String recipient) {
        if (recipient == null || recipient.isBlank() || recipient.length() > 254
                || recipient.indexOf('@') <= 0 || recipient.indexOf('@') == recipient.length() - 1
                || recipient.contains("\r") || recipient.contains("\n")) {
            throw new IllegalArgumentException("A valid recipient email address is required");
        }
        return recipient.trim().toLowerCase(Locale.ROOT);
    }

    private void requireValidOtp(String otp) {
        if (otp == null || !OTP_PATTERN.matcher(otp).matches()) {
            throw new IllegalArgumentException("OTP must contain exactly 6 digits");
        }
    }

    private String mask(String email) {
        if (email == null) return "***";
        int at = email.indexOf('@');
        if (at <= 0) return "***";
        return email.substring(0, Math.min(2, at)) + "***" + email.substring(at);
    }
}
