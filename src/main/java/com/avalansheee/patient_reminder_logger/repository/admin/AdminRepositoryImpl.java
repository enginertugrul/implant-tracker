package com.avalansheee.patient_reminder_logger.repository.admin;

import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.model.entity.Admin;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AdminRepositoryImpl implements IAdminRepository {






    @Override
    public void save(Admin admin, EntityManager em) {
        em.persist(admin);
    }

    @Override
    public void delete(int id, EntityManager em) {
        Admin admin = em.find(Admin.class,id);
        if(admin != null) {
            em.remove(admin);
        } else {
            throw new IllegalArgumentException("Silinecek olan admin bulunumadı!");
        }
    }

    @Override
    public List<Admin> getAll(EntityManager em) {
        return em.createQuery("SELECT a FROM Admin a", Admin.class).getResultList();
    }


    @Override
    public Optional<Admin> findByUsername(String username, EntityManager em) {

        TypedQuery<Admin> query = em.createQuery("""
                SELECT a FROM Admin a WHERE a.username = :username
                """, Admin.class);
        query.setParameter("username", username);
        query.setMaxResults(1);
        List<Admin> result = query.getResultList();
        return result.isEmpty() ? Optional.empty() : Optional.of(result.getFirst());
    }


    @Override
    public Long count(EntityManager em) {
        TypedQuery<Long> countQuery = em.createQuery("""
        SELECT COUNT(a) FROM Admin a""", Long.class);
        return countQuery.getSingleResult();
    }

    @Override
    public void updateLastLogin(int id, LocalDateTime lastLogin, EntityManager em) {
       Query updateQuery = em.createQuery("""
UPDATE Admin a SET a.lastLogin = :lastLogin WHERE a.id = :id
""");
       updateQuery.setParameter("lastLogin", lastLogin);
       updateQuery.setParameter("id", id);
       updateQuery.executeUpdate();

    }
}
