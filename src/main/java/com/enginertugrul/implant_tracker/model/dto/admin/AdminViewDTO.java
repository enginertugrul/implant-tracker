package com.enginertugrul.implant_tracker.model.dto.admin;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;



/**
 * Immutable read-only projection of an {@link com.enginertugrul.implant_tracker.model.entity.Admin}
 * entity, carrying only the fields that are safe and relevant to display in the admin
 * management panel.
 */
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
