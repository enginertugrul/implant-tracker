package com.avalansheee.patient_reminder_logger.di.aware;

import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;

public interface AppointmentServiceAware {

    void setAppointmentService(IAppointmentService appointmentService);
}
