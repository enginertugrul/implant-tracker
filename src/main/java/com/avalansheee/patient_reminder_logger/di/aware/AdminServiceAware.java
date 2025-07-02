package com.avalansheee.patient_reminder_logger.di.aware;

import com.avalansheee.patient_reminder_logger.service.AdminService;

public interface AdminServiceAware {

    void setAdminService(AdminService adminService);

}
