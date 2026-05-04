package com.enginertugrul.implant_tracker.repository.patient;



import com.enginertugrul.implant_tracker.model.entity.Patient;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import java.util.List;

/**
 * Implements the {@link IPatientRepository} contract for JPA-based data access operations on {@link Patient} entities.
 *
 * <p>This implementation executes persistence operations using standard JPA {@link EntityManager} methods,
 * Java Persistence Query Language (JPQL), and the JPA Criteria API. It handles fundamental lifecycle events
 * including persisting new patient records, updating existing ones, and complex paginated searches using dynamic criteria.
 *
 * <p>All operations within this class are stateless and transaction-agnostic. Transaction boundaries and
 * persistence contexts must be managed by the caller by passing an active {@code EntityManager} into each method.
 *
 * @see IPatientRepository
 * @see Patient
 * @see EntityManager
 */
public class PatientRepositoryImpl implements IPatientRepository {




    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Patient patient, EntityManager em) {
        em.persist(patient);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Patient patient, EntityManager em) {
            em.remove(patient);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void update(Patient patient, EntityManager em) {
        em.merge(patient);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Long count(EntityManager em) {
        TypedQuery<Long> countQuery = em.createQuery("""
                        SELECT COUNT(p) FROM Patient p""",
                Long.class);

        return countQuery.getSingleResult();
    }


    /**
     * {@inheritDoc}
     *
     * @implNote Uses the JPA Criteria API to dynamically construct search predicates and apply pagination
     *           offsets. String comparisons for the citizen number are performed by casting the numeric field
     *           to a string within the query.
     */
    @Override
    public List<Patient> findByFieldPaginated(int pageIndex, int pageSize , String search, String searchedField, EntityManager em) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Patient> criteriaQuery = cb.createQuery(Patient.class);
        Root<Patient> patientRoot = criteriaQuery.from(Patient.class);

        Predicate predicate;

        switch(searchedField) {
            case "fullName" -> predicate = cb.like(patientRoot.get(searchedField), "%"+search+"%");
            case "citizenNumber" -> predicate = cb.like(cb.toString(patientRoot.get(searchedField)), search + "%");
            default -> throw new RuntimeException("Patient için geçersiz alan adı!");
        }

        criteriaQuery.select(patientRoot).where(predicate).orderBy(cb.asc(patientRoot.get("id")));
        TypedQuery<Patient> typedQuery = em.createQuery(criteriaQuery);
        typedQuery.setFirstResult((pageIndex-1) * pageSize);
        typedQuery.setMaxResults(pageSize);
        return typedQuery.getResultList();
    }





    /**
     * {@inheritDoc}
     *
     * @implNote Uses the JPA Criteria API to dynamically construct a count query based on the requested
     *           search field, ensuring the predicate logic mirrors {@link #findByFieldPaginated(int, int, String, String, EntityManager)}.
     */
    @Override
    public long countSearchResults(String search,String searchedField, EntityManager em) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> criteriaQuery = cb.createQuery(Long.class);
        Root<Patient> patientRoot = criteriaQuery.from(Patient.class);

        Predicate predicate;

        switch(searchedField) {
            case "fullName" -> predicate = cb.like(patientRoot.get(searchedField), "%"+search+"%");
            case "citizenNumber" -> predicate = cb.like(cb.toString(patientRoot.get(searchedField)), search + "%");
            default -> throw new RuntimeException("Patient için geçersiz alan adı!");
        }

        criteriaQuery.select(cb.count(patientRoot)).where(predicate);

        return em.createQuery(criteriaQuery).getSingleResult();

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Patient findByCitizenNumLazily(long citizenNumber, EntityManager em) {

        TypedQuery<Patient> findQuery = em.createQuery("""
        SELECT p FROM Patient p WHERE p.citizenNumber = :citizenNumber"""
        , Patient.class);
        findQuery.setParameter("citizenNumber", citizenNumber);
        return findQuery.getSingleResult();
    }





}
