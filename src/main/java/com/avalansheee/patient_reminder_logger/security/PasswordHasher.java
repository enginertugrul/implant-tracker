package com.avalansheee.patient_reminder_logger.security;

public interface PasswordHasher {

    String hash(String rawPassword);

    boolean check(String rawPassword, String hashedPassword);

}
