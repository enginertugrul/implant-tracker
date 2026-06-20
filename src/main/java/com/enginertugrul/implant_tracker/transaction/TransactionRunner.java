package com.enginertugrul.implant_tracker.transaction;

import com.enginertugrul.implant_tracker.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

/**
 * Executes {@link TransactionalOperation} work within a JPA transaction boundary backed by a single {@link EntityManagerFactory}.
 * <p>
 * Uses {@link JPAUtil#rollBackTransaction(EntityTransaction)} to attempt rollback when a {@link RuntimeException} escapes the operation.
 * <p>
 * @implNote Each call creates a new {@code EntityManager}, begins a transaction, executes the operation, and commits on success.
 *
 * @apiNote Callers should pass lambdas that use the provided {@code EntityManager} directly and avoid leaking it outside the callback.
 *
 * @see TransactionalOperation
 * @see JPAUtil
 * @see EntityManagerFactory
 */
public class TransactionRunner {

    private final EntityManagerFactory emf;

    public TransactionRunner(EntityManagerFactory emf) {
        this.emf = emf;
    }


    /**
     * Runs a read-write operation inside a transaction and returns the operation result.
     * <p>
     * @param operation the callback that receives an open {@code EntityManager} and performs
     *                 insert, update, or delete work; must not be {@code null}.
     *
     * @return the value returned by {@code operation.execute(em)};
     * may be {@code null} if the operation returns {@code null}.
     *
     * @throws NullPointerException if {@code operation} is {@code null}.
     * @throws RuntimeException if the operation throws a {@code RuntimeException},
     * or if committing the transaction fails; the transaction is rolled back via {@link JPAUtil#rollBackTransaction(EntityTransaction)}.
     *
     * @see TransactionalOperation#execute(EntityManager)
     */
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


    /**
     * Runs a read-only operation inside a transaction and returns the operation result.
     * <p>
     * Configures the underlying Hibernate {@code Session} as default read-only to skip dirty checking for performance.
     * <p>
     * @param operation the callback that receives an open {@code EntityManager} and performs read-only work; must not be {@code null}.
     *
     * @return the value returned by {@code operation.execute(em)}; may be {@code null} if the operation returns {@code null}.
     *
     * @throws NullPointerException if {@code operation} is {@code null}.
     * @throws RuntimeException if the operation throws a {@code RuntimeException},
     * or if committing the transaction fails; the transaction is rolled back via {@link JPAUtil#rollBackTransaction(EntityTransaction)}.
     * @see TransactionalOperation#execute(EntityManager)
     */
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