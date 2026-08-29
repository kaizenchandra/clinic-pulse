package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.config.EmailProperties;
import com.synechisveltiosi.clinicpulse.exception.EmailDeliveryException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceTest {
    private JavaMailSender sender;
    private SimpleMeterRegistry meters;
    private EmailService service;

    @BeforeEach
    void setUp() {
        sender = mock(JavaMailSender.class);
        meters = new SimpleMeterRegistry();
        service = new EmailService(sender,
                new EmailProperties("Clinic Pulse", "no-reply@clinicpulse.com", null, "Verification code"), meters);
        when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
    }

    @Test
    void sendsUtf8MultipartMessageWithoutLeakingOtpIntoMetrics() throws Exception {
        service.sendOtp("  ALICE@EXAMPLE.COM ", "123456", 5);

        ArgumentCaptor<MimeMessage> message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(message.capture());
        assertEquals("Verification code", message.getValue().getSubject());
        assertEquals("alice@example.com", message.getValue().getAllRecipients()[0].toString());
        assertTrue(body(message.getValue()).contains("123456"));
        assertEquals(1.0, meters.get("clinicpulse.email.delivery").tag("result", "sent").counter().count());
    }

    @Test
    void rejectsMalformedInputBeforeCreatingMessage() {
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("bad\r\nBcc:x@y.com", "123456", 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("a@example.com", "12345", 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("a@example.com", "1234567", 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("a@example.com", "abcdef", 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("a@example.com", null, 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp(null, "123456", 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("", "123456", 5));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("a@example.com", "123456", 0));
        assertThrows(IllegalArgumentException.class, () -> service.sendOtp("a@example.com", "123456", 61));
        verifyNoInteractions(sender);
    }

    @Test
    void sendsMessageWithReplyToWhenConfigured() throws Exception {
        EmailService customService = new EmailService(sender,
                new EmailProperties("Clinic Pulse", "no-reply@clinicpulse.com", "support@clinicpulse.com", "Verification code"), meters);

        customService.sendOtp("bob@example.com", "654321", 10);

        ArgumentCaptor<MimeMessage> message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(message.capture());
        assertEquals("support@clinicpulse.com", message.getValue().getReplyTo()[0].toString());
    }

    @Test
    void translatesMailFailureAndRecordsMetric() {
        doThrow(new MailSendException("SMTP unavailable")).when(sender).send(any(MimeMessage.class));
        assertThrows(EmailDeliveryException.class,
                () -> service.sendOtp("alice@example.com", "123456", 5));
        assertEquals(1.0, meters.get("clinicpulse.email.delivery").tag("result", "failed").counter().count());
    }

    private String body(Part part) throws Exception {
        Object content = part.getContent();
        if (content instanceof String text) return text;
        if (content instanceof Multipart multipart) {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < multipart.getCount(); i++) result.append(body(multipart.getBodyPart(i)));
            return result.toString();
        }
        return "";
    }
}
