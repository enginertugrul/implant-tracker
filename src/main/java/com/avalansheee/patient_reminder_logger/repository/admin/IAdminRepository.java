package com.avalansheee.patient_reminder_logger.repository.admin;



import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IAdminRepository {


    void save(Admin admin, EntityManager em);
    void delete(int id, EntityManager em);
    List<Admin> getAll(EntityManager em);
    Long count(EntityManager em);
    Optional<Admin> findByUsername(String username, EntityManager em);
    void updateLastLogin(int id, LocalDateTime lastLogin, EntityManager em);

}
