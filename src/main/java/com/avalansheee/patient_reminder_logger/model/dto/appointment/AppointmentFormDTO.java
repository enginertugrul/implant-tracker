package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public final class AppointmentFormDTO {
    private final LocalDate recordDate;
    private final String description;
    private final String doctorName;
    private final String implantBrand;
    private final String daysAfter;
    private final Boolean status;

    public AppointmentFormDTO(LocalDate recordDate, String description, String doctorName, String implantBrand, String daysAfter, Boolean status) {
        this.recordDate = recordDate;
        this.description = description;
        this.doctorName = doctorName;
        this.implantBrand = implantBrand;
        this.daysAfter = daysAfter;
        this.status = status;
    }



}
