package com.avalansheee.patient_reminder_logger;

import com.avalansheee.patient_reminder_logger.controller.InteractiveController;
import com.avalansheee.patient_reminder_logger.controller.AppointmentEditController;

public class ServiceManager {

    private final AppointmentService appointmentService;



    ServiceManager(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;


    }




    public void injectDependencies(InteractiveController controller) {

        if (controller instanceof AppointmentServiceAware) {
            ((AppointmentServiceAware)controller).setApptService(appointmentService);
        }


        if (controller instanceof AppointmentEditController) {
            Appointment appointment = appointmentService.getAppointment();
            ((AppointmentEditController) controller).passApptToUpdate(appointment);
        }

    }

}
