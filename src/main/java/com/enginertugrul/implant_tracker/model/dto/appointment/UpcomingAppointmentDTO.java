package com.enginertugrul.implant_tracker.model.dto.appointment;

import lombok.Getter;
import java.time.LocalDate;



/**
 * Immutable lightweight projection of a pending {@link com.enginertugrul.implant_tracker.model.entity.Appointment}
 * whose {@code scheduledDate} is strictly after today — carrying only {@code appointmentId},
 * {@code recordDate}, {@code patientName}, and a positive {@code daysLeft} countdown
 */
@Getter
public final class UpcomingAppointmentDTO {

    private final int appointmentId;
    private final LocalDate recordDate;
    private final String patientName;
    private final Short daysLeft;

    public UpcomingAppointmentDTO(int appointmentId, LocalDate recordDate, String patientName, Short daysLeft) {
        this.appointmentId = appointmentId;
        this.recordDate = recordDate;
        this.patientName = patientName;
        this.daysLeft = daysLeft;
    }
}
