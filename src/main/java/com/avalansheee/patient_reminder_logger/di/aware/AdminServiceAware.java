package com.avalansheee.patient_reminder_logger.di.aware;

import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;

public interface AdminServiceAware {

    void setAdminService(IAdminService adminService);

}
