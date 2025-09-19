package com.avalansheee.patient_reminder_logger.exceptions;

public class DuplicateAdminException extends RuntimeException {
    public DuplicateAdminException(String message) {
        super(message);
    }
    public DuplicateAdminException(String message, Exception cause) {
        super(message, cause);
    }
}
