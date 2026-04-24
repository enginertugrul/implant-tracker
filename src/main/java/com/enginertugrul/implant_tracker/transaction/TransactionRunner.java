package com.enginertugrul.implant_tracker.transaction;

import com.enginertugrul.implant_tracker.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

public class TransactionRunner {

    private final EntityManagerFactory emf;

    public TransactionRunner(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // For Read-Write operations (Insert, Update, Delete)
    public <T> T executeInTransaction(TransactionalOperation<T> operation) {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            T result = operation.execute(em);

            tx.commit();
            return result;
        } catch (RuntimeException re) {
            JPAUtil.rollBackTransaction(tx);
            throw re;
        }
    }



    public <T> T executeReadOnly(TransactionalOperation<T> operation) {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            // Tell Hibernate to skip dirty checking for performance
            em.unwrap(org.hibernate.Session.class).setDefaultReadOnly(true);

            T result = operation.execute(em);

            tx.commit();
            return result;
        } catch (RuntimeException re) {
            JPAUtil.rollBackTransaction(tx);
            throw re;
        }
    }




}