package com.enginertugrul.implant_tracker.repository.admin;

import com.enginertugrul.implant_tracker.model.entity.Admin;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;




/**
 * Implements the {@link IAdminRepository} contract for JPA-based data access operations on {@link Admin} entities.
 *
 * <p>This implementation executes persistence operations using standard JPA {@link EntityManager} methods
 * and Java Persistence Query Language (JPQL). It handles fundamental lifecycle events including persisting
 * new administrative accounts, deleting existing ones, and querying by unique identifiers such as usernames.
 *
 * <p>All operations within this class are stateless and transaction-agnostic. Transaction boundaries and
 * persistence contexts must be managed by the caller by passing an active {@code EntityManager} into each method.
 *
 * @see IAdminRepository
 * @see Admin
 * @see EntityManager
 */
public class AdminRepositoryImpl implements IAdminRepository {




    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Admin admin, EntityManager em) {
        em.persist(admin);
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Admin admin, EntityManager em) {
        em.remove(admin);
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public List<Admin> getAll(EntityManager em) {
        return em.createQuery("SELECT a FROM Admin a ORDER BY a.id", Admin.class).getResultList();
    }



    /**
     * {@inheritDoc}
     */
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



    /**
     * {@inheritDoc}
     */
    @Override
    public Long count(EntityManager em) {
        TypedQuery<Long> countQuery = em.createQuery("""
        SELECT COUNT(a) FROM Admin a""", Long.class);
        return countQuery.getSingleResult();
    }



    /**
     * {@inheritDoc}
     */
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
