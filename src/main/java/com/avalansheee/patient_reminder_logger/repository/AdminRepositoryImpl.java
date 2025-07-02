package com.avalansheee.patient_reminder_logger.repository;

import com.avalansheee.patient_reminder_logger.model.Admin;
import jakarta.persistence.EntityManager;

import java.util.List;

public class AdminRepositoryImpl implements AdminRepository {

    private EntityManager em;


    @Override
    public Boolean validateAdmin(String username, String password) {

        return em.createQuery("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Admin u WHERE u.username = :username AND u.password = :password", Boolean.class)
                .setParameter("username", username)
                .setParameter("password", password)
                .getSingleResult();

    }

    @Override
    public void setEntityManager(EntityManager em) {
        this.em = em;
    }

    @Override
    public void saveAdmin(Admin admin) {
        em.persist(admin);
    }

    @Override
    public List<Admin> getAdmins() {
        return em.createQuery("SELECT u FROM Admin u", Admin.class).getResultList();
    }

    @Override
    public void removeAdmin(Admin admin) {
        Admin managedAdmin = em.contains(admin) ? admin : em.merge(admin);
        em.remove(managedAdmin);


    }


}
