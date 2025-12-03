package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;


import java.time.LocalDate;


@Getter
public final class UpcomingAppointmentDTO {

    private final int appointmentId;
    private final LocalDate recordDate;
    private final String patientName;
    private final Long daysLeft;

    public UpcomingAppointmentDTO(int appointmentId, LocalDate recordDate, String patientName, Long daysLeft) {
        this.appointmentId = appointmentId;
        this.recordDate = recordDate;
        this.patientName = patientName;
        this.daysLeft = daysLeft;
    }
}
