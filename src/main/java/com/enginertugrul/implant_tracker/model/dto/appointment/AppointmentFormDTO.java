package com.enginertugrul.implant_tracker.model.dto.appointment;

import lombok.Getter;
import java.time.LocalDate;




/**
 * Immutable carrier for raw appointment form input — record date, description, doctor name,
 * implant brand, scheduled date, and notification status
 */
@Getter
public final class AppointmentFormDTO {
    private final LocalDate recordDate;
    private final String description;
    private final String doctorName;
    private final String implantBrand;
    private final LocalDate scheduledDate;
    private final Boolean status;

    public AppointmentFormDTO(LocalDate recordDate, String description, String doctorName, String implantBrand, LocalDate scheduledDate, Boolean status) {
        this.recordDate = recordDate;
        this.description = description;
        this.doctorName = doctorName;
        this.implantBrand = implantBrand;
        this.scheduledDate = scheduledDate;
        this.status = status;
    }



}
