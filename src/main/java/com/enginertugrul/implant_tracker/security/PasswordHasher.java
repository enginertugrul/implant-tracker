package com.enginertugrul.implant_tracker.security;

/**
 * Contract for hashing and verifying credentials in the security layer.
 *
 * @apiNote Callers must supply non-empty raw passwords and a hash string produced by a compatible implementation.
 *
 * @see com.enginertugrul.implant_tracker.security.JBCryptPasswordHasher
 */
public interface PasswordHasher {


    /**
     * Produces a password hash suitable for persistent storage and later verification.
     *
     * @param rawPassword the plaintext password to be hashed; must not be {@code null} and must not be empty.
     *
     * @return the encoded hash string that represents {@code rawPassword}; never {@code null}.
     *
     * @throws IllegalArgumentException if {@code rawPassword} is {@code null} or empty.
     */
    String hash(String rawPassword);


    /**
     * Verifies a raw password against a previously stored hash.
     *
     * @param rawPassword    the plaintext password to verify.
     * @param hashedPassword the stored hash to compare against.
     *
     * @return {@code true} when {@code rawPassword} matches {@code hashedPassword}; {@code false} otherwise.
     *
     * @implSpec Implementations must return {@code false} when {@code rawPassword} does not match {@code hashedPassword}
     * and must not mutate either argument.
     */
    boolean check(String rawPassword, String hashedPassword);

}
