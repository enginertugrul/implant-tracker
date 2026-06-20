package com.enginertugrul.implant_tracker.model.dto.appointment;

import lombok.Getter;
import java.time.LocalDate;



/**
 * Immutable projection of a pending {@link com.enginertugrul.implant_tracker.model.entity.Appointment}
 * whose {@code scheduledDate} is on or before today — carrying contact details alongside a
 * non-positive {@code daysLeft} value
 */
@Getter
public final class AlarmedAppointmentDTO {

    private final int appointmentId;
    private final LocalDate recordDate;
    private final String patientName;
    private final String description;
    private final Long patientPhoneNumber;
    private final Short daysLeft;

    public AlarmedAppointmentDTO(int appointmentId ,LocalDate recordDate, String patientName, String description, Long patientPhoneNumber, Short daysLeft) {
        this.appointmentId = appointmentId;
        this.recordDate = recordDate;
        this.patientName = patientName;
        this.description = description;
        this.patientPhoneNumber = patientPhoneNumber;
        this.daysLeft = daysLeft;
    }
}
