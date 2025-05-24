package com.avalansheee.patient_reminder_logger;

public class ServiceManager {

    private final AppointmentService appointmentService;


    ServiceManager(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }




    public void injectDependencies(InteractiveController controller) {

        if (controller instanceof AppointmentServiceAware) {
            ((AppointmentServiceAware)controller).setApptService(appointmentService);
        }

        if (controller instanceof UpdatePageController) {
            Appointment appointment = appointmentService.getAppointment();
            ((UpdatePageController) controller).passApptToUpdate(appointment);
        }

    }

}
