package com.avalansheee.patient_reminder_logger.service;

import com.avalansheee.patient_reminder_logger.model.Admin;
import com.avalansheee.patient_reminder_logger.repository.AdminRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;


import java.util.List;

public class AdminServiceImpl implements AdminService {


private final AdminRepository adminRepository;
private final EntityManagerFactory emf;

    public AdminServiceImpl(AdminRepository adminRepository, EntityManagerFactory emf) {
        this.adminRepository = adminRepository;
        this.emf = emf;
    }

    @Override
    public Boolean validateAdmin(String username, String password) {
        EntityManager em = emf.createEntityManager();
        adminRepository.setEntityManager(em);
        Boolean result = adminRepository.validateAdmin(username, password);
        em.close();
        return result;
    }

    @Override
    public void addAdmin(Admin admin) {
        EntityManager em =  emf.createEntityManager();
        adminRepository.setEntityManager(em);

        em.getTransaction().begin();
        adminRepository.saveAdmin(admin);
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public List<Admin> getAdmin() {
        EntityManager em =  emf.createEntityManager();
        adminRepository.setEntityManager(em);
        List<Admin> admins =  adminRepository.getAdmins();
        em.close();
        return admins;
    }

    @Override
    public void deleteAdmin(Admin admin) {
        EntityManager em = emf.createEntityManager();
        adminRepository.setEntityManager(em);

        em.getTransaction().begin();
        adminRepository.removeAdmin(admin);
        em.getTransaction().commit();
        em.close();


    }




















}
