package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;
import java.time.LocalDate;


@Getter
public final class UpcomingAppointmentDTO {

    private final LocalDate recordDate;
    private final String patientName;
    private final Long daysLeft;

    public UpcomingAppointmentDTO(LocalDate recordDate, String patientName, Long daysLeft) {
        this.recordDate = recordDate;
        this.patientName = patientName;
        this.daysLeft = daysLeft;
    }


}
