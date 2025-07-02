package com.avalansheee.patient_reminder_logger.service;

import com.avalansheee.patient_reminder_logger.model.Admin;

import java.util.List;

public interface AdminService {

    Boolean validateAdmin(String username, String password);

    void addAdmin(Admin admin);

    List<Admin> getAdmin();

    void deleteAdmin(Admin admin);
}
