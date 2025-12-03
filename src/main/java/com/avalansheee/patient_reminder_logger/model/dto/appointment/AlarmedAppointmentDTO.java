package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;



import java.time.LocalDate;


@Getter
public final class AlarmedAppointmentDTO {

    private final int appointmentId;
    private final LocalDate recordDate;
    private final String patientName;
    private final String description;
    private final Long patientPhoneNumber;
    private final Long daysLeft;

    public AlarmedAppointmentDTO(int appointmentId ,LocalDate recordDate, String patientName, String description, Long patientPhoneNumber, Long daysLeft) {
        this.appointmentId = appointmentId;
        this.recordDate = recordDate;
        this.patientName = patientName;
        this.description = description;
        this.patientPhoneNumber = patientPhoneNumber;
        this.daysLeft = daysLeft;
    }
}
