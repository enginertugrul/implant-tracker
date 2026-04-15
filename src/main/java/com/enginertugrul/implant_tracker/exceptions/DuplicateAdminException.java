package com.enginertugrul.implant_tracker.exceptions;

public class DuplicateAdminException extends RuntimeException {
    public DuplicateAdminException() {
        super("Kullanıcı adı zaten mevcut! Lütfen farklı bir kullanıcı adıyla kayıt olunuz.");
    }

}
