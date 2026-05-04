package com.enginertugrul.implant_tracker.model.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;



/**
 * JPA entity persisted to the {@code admins} database table, representing a single
 * application administrator account.
 *
 * <p>Username normalization (trim and lowercase) and password-hash length validation are
 * enforced at construction time; neither value can be set to an invalid state through the
 * public API.
 *
 * <p>The no-argument constructor is {@code PROTECTED} and exists solely to satisfy the
 * JPA specification. Application code must use
 * {@link Admin#Admin(String, String)} to create valid instances.
 *
 * @see com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl
 * @see com.enginertugrul.implant_tracker.repository.admin.AdminRepositoryImpl
 *
 * @implNote Username normalization ({@code trim()} then {@code toLowerCase()}) is applied
 * inside {@code validateUsername}, so the value stored in the database may differ from the
 * raw input supplied by the caller. Password validation only checks that the hash is at
 * least 50 characters long, consistent with JBCrypt's default 60-character output, to
 * preserve a safety margin if the hashing implementation changes. The constructor never
 * hashes a raw password; callers are responsible for supplying an already-hashed value.
 *
 */
@Entity
@Table(name = "admins")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin {

    @Id
    @GeneratedValue (strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name= "password_hash" ,nullable = false)
    private String passwordHash;

    @Column(name= "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;




    /**
     * Constructs a fully validated {@code Admin} with a normalized username, a pre-computed
     * password hash, a {@code createdAt} and {@code lastLogin} dates set to the current date.
     *
     * <p>The username is trimmed and converted to lowercase before being stored. The
     * {@code createdAt} field is set automatically and cannot be supplied by the caller.
     *
     * @param rawUsername  the desired administrator username; must not be {@code null}, must
     *                     not be blank, and must be at least 5 characters long (before
     *                     trimming).
     * @param passwordHash a pre-computed hash of the administrator's password; must not be
     *                     {@code null}, must not be blank, and must be at least 50 characters
     *                     long to satisfy the minimum hash-length requirement.
     * @throws IllegalArgumentException if {@code rawUsername} is {@code null}, blank, or
     *                                  shorter than 5 characters; or if {@code passwordHash}
     *                                  is {@code null}, blank, or shorter than 50 characters.
     */
    public Admin(String rawUsername, String passwordHash) {
        this.username = validateUsername(rawUsername);
        this.passwordHash = validateHashPassword(passwordHash);
        setCreatedAtToNow();
        recordLogin();
    }




    private String validateUsername(String rawUsername) {
        if(rawUsername == null || rawUsername.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı adı boş bırakılamaz!");
        }
        if (rawUsername.length() < 5) {
            throw new IllegalArgumentException("Güvenlik için kullanıcı adı en az 5 karakter olmalıdır!");
        }

        return rawUsername.trim().toLowerCase();
    }




    private String validateHashPassword(String passwordHash) {
        if(passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Şifre hashlenemedi! Lütfen yazılım sağlayıcınıza danışınız...");
        }

        // In JBCrypt, its default by 60, but need to make sure it has to be at least 50,
        // to ensure security if any change on the hashing algorithm implementation later.
        if (passwordHash.length() < 50) {
            throw new IllegalArgumentException("Yetersiz/eksik şifre hash'leme. Lütfen yazılım sağlayıcınıza danışınız...");
        }

        return passwordHash;
    }




    private void setCreatedAtToNow() {
        this.createdAt = LocalDate.now();
    }

    private void recordLogin() {
        this.lastLogin = LocalDateTime.now();
    }



}
