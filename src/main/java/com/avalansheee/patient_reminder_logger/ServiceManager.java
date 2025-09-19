package com.avalansheee.patient_reminder_logger;

import com.avalansheee.patient_reminder_logger.controller.InteractiveController;
import com.avalansheee.patient_reminder_logger.controller.AlterationController;

public class ServiceManager {

    private final AppointmentService appointmentService;



    ServiceManager(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;


    }




    public void injectDependencies(InteractiveController controller) {

        if (controller instanceof AppointmentServiceAware) {
            ((AppointmentServiceAware)controller).setApptService(appointmentService);
        }


        if (controller instanceof AlterationController) {
            Appointment appointment = appointmentService.getAppointment();
            ((AlterationController) controller).passApptToUpdate(appointment);
        }

    }

}
