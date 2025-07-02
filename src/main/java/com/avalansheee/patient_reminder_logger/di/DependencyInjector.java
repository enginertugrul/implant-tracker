package com.avalansheee.patient_reminder_logger.di;


import com.avalansheee.patient_reminder_logger.AppointmentService;
import com.avalansheee.patient_reminder_logger.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.controller.BaseController;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.service.AdminService;

public class DependencyInjector {

    public static void injectDependencies(BaseController controller) {

        ServiceLocator locator = ServiceLocator.getInstance();

        if(controller instanceof AdminServiceAware) {
            ((AdminServiceAware) controller).setAdminService(locator.getService(AdminService.class));
        }

        if(controller instanceof AppointmentServiceAware) {
            ((AppointmentServiceAware)controller).setApptService(locator.getService(AppointmentService.class));
        }



    }


}
