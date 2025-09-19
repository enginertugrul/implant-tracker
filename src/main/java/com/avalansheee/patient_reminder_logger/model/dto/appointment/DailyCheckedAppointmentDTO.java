package com.avalansheee.patient_reminder_logger.model.dto.appointment;

import lombok.Getter;

import java.util.List;

@Getter
public final class DailyCheckedAppointmentDTO {

    private final List<AlarmedAppointmentDTO> alarmedAppointmentDTOList;
    private final List<UpcomingAppointmentDTO> upcomingAppointmentDTOList;

    public DailyCheckedAppointmentDTO(List<AlarmedAppointmentDTO> alarmedAppointmentDTOList, List<UpcomingAppointmentDTO> upcomingAppointmentDTOList) {
        this.alarmedAppointmentDTOList = alarmedAppointmentDTOList;
        this.upcomingAppointmentDTOList = upcomingAppointmentDTOList;
    }
}
