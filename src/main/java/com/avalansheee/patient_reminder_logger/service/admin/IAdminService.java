package com.avalansheee.patient_reminder_logger.service.admin;

import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import java.util.List;

public interface IAdminService {

    void register(AdminFormDTO adminFormDTO);
    boolean login(AdminFormDTO adminFormDTO);
    List<AdminViewDTO> getAdmins();
    long getAdminCount();
    void deleteAdmin(String username);

}
