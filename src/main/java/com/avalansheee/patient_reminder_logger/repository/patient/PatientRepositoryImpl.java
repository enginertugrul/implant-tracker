package com.avalansheee.patient_reminder_logger.repository.patient;



import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import java.util.List;

public class PatientRepositoryImpl implements IPatientRepository {




    @Override
    public void save(Patient patient, EntityManager em) {
        em.persist(patient);
    }

    @Override
    public void delete(int id, EntityManager em) {
        Patient patient = em.find(Patient.class, id);
        if (patient != null) {
            em.remove(patient);
        } else {
            throw new IllegalArgumentException("Seçilen hasta bulunamadı");
        }
    }

    @Override
    public void update(Patient updatedPatient, EntityManager em) {
        em.merge(updatedPatient);
    }

    @Override
    public Long count(EntityManager em) {
        TypedQuery<Long> typedQuery = em.createQuery("""
                SELECT COUNT(p) FROM Patient p""",
                Long.class);

        return typedQuery.getSingleResult();
    }


    @Override
    public List<Patient> findBySearch(String search , EntityManager em) {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Patient> criteriaQuery = cb.createQuery(Patient.class);
        Root<Patient> patientRoot = criteriaQuery.from(Patient.class);

        Predicate namePredicate = cb.like(patientRoot.get("fullName"), search+"%");
        Predicate citizenNumberPredicate = cb.like(cb.toString(patientRoot.get("citizenNumber")), search + "%");
        Predicate finalPredicate = cb.or(namePredicate, citizenNumberPredicate);

        criteriaQuery.select(patientRoot).where(finalPredicate);

        return em.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public Patient findByCitizenNumber(Long citizenNumber, EntityManager em) {

        TypedQuery<Patient> findQuery = em.createQuery("""
        SELECT p FROM Patient p WHERE p.citizenNumber = :citizenNumber"""
        , Patient.class);
        findQuery.setParameter("citizenNumber", citizenNumber);
        return findQuery.getSingleResult();
    }

    @Override
    public Patient findById(int id, EntityManager em) {
        return em.find(Patient.class , id);
    }
}
