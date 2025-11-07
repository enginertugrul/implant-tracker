package com.avalansheee.patient_reminder_logger.exceptions;

public class DuplicateAdminException extends RuntimeException {
    public DuplicateAdminException() {
        super("Kullanıcı adı zaten mevcut! Lütfen farklı bir kullanıcı adıyla kayıt olunuz.");
    }

}
