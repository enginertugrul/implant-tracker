package com.avalansheee.patient_reminder_logger.di;


import com.avalansheee.patient_reminder_logger.controller.BaseController;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.di.aware.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.di.aware.PatientServiceAware;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;

public class DependencyInjector {

    public static void injectDependencies(BaseController controller) {

        ServiceLocator locator = ServiceLocator.getInstance();

        if(controller instanceof AdminServiceAware) {
            ((AdminServiceAware) controller).setAdminService(locator.getService(IAdminService.class));
        }

        if(controller instanceof AppointmentServiceAware) {
            ((AppointmentServiceAware) controller).setAppointmentService(locator.getService(IAppointmentService.class));
        }

        if (controller instanceof PatientServiceAware) {
            ((PatientServiceAware) controller).setPatientService(locator.getService(IPatientService.class));
        }




    }


}
