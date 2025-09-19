package com.avalansheee.patient_reminder_logger.exceptions;

public class AuthenticationException extends RuntimeException {
    public AuthenticationException() {
        super("Kullanıcı adı veya şifre hatalı . Giriş bilgilerinizi kontrol ederek tekrar deneyiniz.");
    }
    public AuthenticationException(String message, Exception cause) {
        super(message, cause);
    }
}
