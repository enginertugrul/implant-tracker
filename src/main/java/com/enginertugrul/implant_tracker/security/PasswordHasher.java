package com.enginertugrul.implant_tracker.security;

public interface PasswordHasher {

    String hash(String rawPassword);

    boolean check(String rawPassword, String hashedPassword);

}
