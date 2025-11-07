package com.avalansheee.patient_reminder_logger.model.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    public Admin(String rawUsername, String passwordHash) {
        this.username = validateUsername(rawUsername);
        this.passwordHash = validateHashPassword(passwordHash);
        setCreatedAtToNow();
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

        if (passwordHash.length() < 50) {  // In JBCrypt, its default by 60, but need to make sure it has to be at least 50, to ensure security if any change on the hashing algorithm implementation later.
            throw new IllegalArgumentException("Yetersiz/eksik şifre hash'leme. Lütfen yazılım sağlayıcınıza danışınız...");
        }

        return passwordHash;
    }




    private void setCreatedAtToNow() {
        this.createdAt = LocalDate.now();
    }



}
