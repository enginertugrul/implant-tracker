package com.enginertugrul.implant_tracker.transaction;

import jakarta.persistence.EntityManager;

/**
 * Encapsulates a unit of work that executes against a JPA {@link EntityManager} within a transaction managed by {@link TransactionRunner}.
 * <p>
 * Implementations must perform their work using the provided {@code EntityManager} and may return a value of type {@code T}.
 *
 * @param <T> the result type returned by {@link #execute(EntityManager)}; may be {@code Void} when no result is needed.
 *
 * @apiNote Prefer lambda expressions that avoid capturing and storing the {@code EntityManager} outside the callback.
 *
 * @see TransactionRunner
 * @see EntityManager
 */
@FunctionalInterface
public interface TransactionalOperation<T> {

    /**
     * Executes the unit of work using the provided {@link EntityManager} and returns the result.
     * <p>
     * @param em the {@code EntityManager} bound to the current transaction; must not be {@code null}.
     *
     * @return the domain-specific result of the operation; may be {@code null} if the operation has no meaningful result.
     *
     * @throws NullPointerException if {@code em} is {@code null} and the implementation dereferences it.
     *
     * @implSpec Implementations must not close the {@code EntityManager} or manage the transaction boundaries.
     */
    T execute(EntityManager em);
}
