package com.enginertugrul.implant_tracker.model.dto.appointment;

import lombok.Getter;
import java.util.List;



/**
 * Immutable aggregate returned by
 * {@link com.enginertugrul.implant_tracker.service.appointment.IAppointmentService#getReminderSummary(int)}
 * that groups the result of a single pending-appointment query into two mutually exclusive
 * lists — {@link AlarmedAppointmentDTO} for overdue entries and {@link UpcomingAppointmentDTO}
 * for future entries — consumed together by the home screen controller to populate both
 * reminder tables in one service call.
 */
@Getter
public final class AppointmentReminderSummaryDTO {

    private final List<AlarmedAppointmentDTO> alarmedAppointments;
    private final List<UpcomingAppointmentDTO> upcomingAppointments;

    public AppointmentReminderSummaryDTO(List<AlarmedAppointmentDTO> alarmedAppointments, List<UpcomingAppointmentDTO> upcomingAppointments) {
        this.alarmedAppointments = alarmedAppointments;
        this.upcomingAppointments = upcomingAppointments;
    }
}
