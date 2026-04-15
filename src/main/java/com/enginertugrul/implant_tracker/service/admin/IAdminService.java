package com.enginertugrul.implant_tracker.service.admin;

import com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminViewDTO;
import java.util.List;

public interface IAdminService {

    void register(AdminFormDTO adminFormDTO);
    boolean login(AdminFormDTO adminFormDTO);
    List<AdminViewDTO> getAdmins();
    long getAdminCount();
    void deleteAdmin(String username);

}
