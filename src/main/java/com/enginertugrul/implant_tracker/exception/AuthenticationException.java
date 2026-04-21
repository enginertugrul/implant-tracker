package com.enginertugrul.implant_tracker.exception;

public class AuthenticationException extends RuntimeException {

    public AuthenticationException() {
        super("Kullanıcı adı veya şifre hatalı . Giriş bilgilerinizi kontrol ederek tekrar deneyiniz.");
    }

}
