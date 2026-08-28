package com.synechisveltiosi.clinicpulse.payment.adapter.in.web;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway.WebhookAuthenticationException;
import com.synechisveltiosi.clinicpulse.payment.application.PaymentException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice(basePackages = "com.synechisveltiosi.clinicpulse.payment")
public class PaymentExceptionHandler {
    @ExceptionHandler(PaymentException.class)
    ProblemDetail payment(PaymentException e, HttpServletRequest r) {
        return problem(e.status(), e.code(), e.getMessage(), r);
    }

    @ExceptionHandler(WebhookAuthenticationException.class)
    ProblemDetail webhook(WebhookAuthenticationException e, HttpServletRequest r) {
        return problem(HttpStatus.UNAUTHORIZED, "INVALID_WEBHOOK_SIGNATURE", "Webhook authentication failed", r);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail denied(AccessDeniedException e, HttpServletRequest r) {
        return problem(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied", r);
    }

    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail state(IllegalStateException e, HttpServletRequest r) {
        return problem(HttpStatus.CONFLICT, "INVALID_STATE_TRANSITION", e.getMessage(), r);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail bad(IllegalArgumentException e, HttpServletRequest r) {
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", e.getMessage(), r);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException e, HttpServletRequest r) {
        ProblemDetail p = problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", r);
        p.setProperty("violations", e.getBindingResult().getFieldErrors().stream().map(x -> Map.of("field", x.getField(), "message", Objects.requireNonNullElse(x.getDefaultMessage(), "Invalid value"))).toList());
        return p;
    }

    private ProblemDetail problem(HttpStatus status, String code, String message, HttpServletRequest r) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, message);
        p.setTitle(status.getReasonPhrase());
        p.setProperty("code", code);
        p.setProperty("correlationId", Objects.requireNonNullElse(r.getHeader("X-Correlation-Id"), "unavailable"));
        p.setProperty("timestamp", Instant.now());
        return p;
    }
}
