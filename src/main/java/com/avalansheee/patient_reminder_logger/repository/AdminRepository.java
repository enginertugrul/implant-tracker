package com.avalansheee.patient_reminder_logger.repository;



import com.avalansheee.patient_reminder_logger.model.Admin;
import jakarta.persistence.EntityManager;

import java.util.List;

public interface AdminRepository {

    void setEntityManager(EntityManager em);
    Boolean validateAdmin(String username, String password);
    void saveAdmin(Admin admin);
    List<Admin> getAdmins();
    void removeAdmin(Admin admin);
}
