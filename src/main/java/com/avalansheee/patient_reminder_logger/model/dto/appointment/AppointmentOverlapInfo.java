package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public final class AppointmentOverlapInfo {

    private final LocalDate scheduledDate;
    private final int overlapCount;

    public AppointmentOverlapInfo(LocalDate scheduledDate, int overlapCount) {
        this.scheduledDate = scheduledDate;
        this.overlapCount = overlapCount;
    }
}

