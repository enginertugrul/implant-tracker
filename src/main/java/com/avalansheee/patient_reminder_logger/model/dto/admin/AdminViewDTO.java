package com.avalansheee.patient_reminder_logger.model.dto.admin;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Getter
public final class AdminViewDTO {

    private final String username;
    private final LocalDate createdAt;
    private final LocalDateTime lastLogin;

    public AdminViewDTO(String username, LocalDate createdAt, LocalDateTime lastLogin) {
        this.username = username;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
    }

}
