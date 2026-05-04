package com.enginertugrul.implant_tracker.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt implementation of {@link PasswordHasher}.
 *
 * @implNote This implementation hard-codes the BCrypt cost factor to {@code 12} to balance security and performance for the current deployment profile.
 *
 * @see PasswordHasher
 * @see BCrypt
 */
public class JBCryptPasswordHasher implements PasswordHasher{


    /**
     {@inheritDoc}
     */
    @Override
    public String hash(String rawPassword) {
        if(rawPassword == null || rawPassword.isEmpty()){
            throw new IllegalArgumentException("Şifre boş bırakılamaz!");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
    }


    /**
     {@inheritDoc}
     */
    @Override
    public boolean check(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
