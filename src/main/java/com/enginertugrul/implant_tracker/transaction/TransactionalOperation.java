package com.enginertugrul.implant_tracker.transaction;

import jakarta.persistence.EntityManager;

@FunctionalInterface
public interface TransactionalOperation<T> {

    T execute(EntityManager em);
}
