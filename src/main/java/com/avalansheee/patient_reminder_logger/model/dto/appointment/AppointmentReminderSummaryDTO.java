package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;

import java.util.List;

@Getter
public final class AppointmentReminderSummaryDTO {

    private final List<AlarmedAppointmentDTO> alarmedAppointments;
    private final List<UpcomingAppointmentDTO> upcomingAppointments;

    public AppointmentReminderSummaryDTO(List<AlarmedAppointmentDTO> alarmedAppointments, List<UpcomingAppointmentDTO> upcomingAppointments) {
        this.alarmedAppointments = alarmedAppointments;
        this.upcomingAppointments = upcomingAppointments;
    }
}
