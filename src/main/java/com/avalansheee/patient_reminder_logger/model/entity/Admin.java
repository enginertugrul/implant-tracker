package com.avalansheee.patient_reminder_logger.model.entity;


import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.utils.PasswordUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    public Admin(String rawUsername, String rawPassword) {
        this.username = validateUsername(rawUsername);
        this.passwordHash = validateHashPassword(rawPassword);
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

    private String validateHashPassword(String rawPassword) {
        if(rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Şifre boş bırakılamaz!");
        }
        if(rawPassword.length() < 5) {
            throw new IllegalArgumentException("Güvenlik için şifre en az 5 karakter olmalıdır!");
        }
        return PasswordUtil.hashPassword(rawPassword);
    }




    private void setCreatedAtToNow() {
        this.createdAt = LocalDate.now();
    }


    public void login(String rawPassword) {
        if (createdAt == null) {
            throw new IllegalStateException("Oluşturulma tarihi olmayan bir admin giriş yapamaz!");
        }

        if(!PasswordUtil.checkPassword(rawPassword, this.passwordHash)) {
            throw new AuthenticationException();
        }

        setLastLogin();


    }

    private void setLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }


}
