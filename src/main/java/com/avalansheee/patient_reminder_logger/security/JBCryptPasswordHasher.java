package com.avalansheee.patient_reminder_logger.security;

import org.mindrot.jbcrypt.BCrypt;

public class JBCryptPasswordHasher implements PasswordHasher{


    @Override
    public String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
    }

    @Override
    public boolean check(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
