package com.enginertugrul.implant_tracker.model.dto.admin;

import lombok.Getter;

@Getter
public final class AdminFormDTO {


    private final String username;
    private final String rawPassword;

    public AdminFormDTO(String username, String rawPassword) {
        this.username = username;
        this.rawPassword = rawPassword;
    }

}
