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
    public Long count(EntityManager em) {
        TypedQuery<Long> countQuery = em.createQuery("""
                SELECT COUNT(p) FROM Patient p""",
                Long.class);

        return countQuery.getSingleResult();
    }


    @Override
    public List<Patient> findByFieldPaginated(int pageIndex, int pageSize , String search, String searchedField, EntityManager em) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Patient> criteriaQuery = cb.createQuery(Patient.class);
        Root<Patient> patientRoot = criteriaQuery.from(Patient.class);

        Predicate predicate = null;

        if(searchedField.equals("fullName")) {
            predicate = cb.like(patientRoot.get(searchedField),"%" + search + "%");
        }else if(searchedField.equals("citizenNumber")) {
            predicate = cb.like(cb.toString(patientRoot.get(searchedField)), search + "%");
        }

        criteriaQuery.select(patientRoot).where(predicate).orderBy(cb.asc(patientRoot.get("id")));
        TypedQuery<Patient> typedQuery = em.createQuery(criteriaQuery);
        typedQuery.setFirstResult((pageIndex-1) * pageSize);
        typedQuery.setMaxResults(pageSize);
        return typedQuery.getResultList();
    }





    @Override
    public long countSearchResults(String search,String searchedField, EntityManager em) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> criteriaQuery = cb.createQuery(Long.class);
        Root<Patient> patientRoot = criteriaQuery.from(Patient.class);

        Predicate predicate = null;

        if (searchedField.equals("fullName")) {
            predicate = cb.like(patientRoot.get(searchedField), "%"+search+"%");
        }else if(searchedField.equals("citizenNumber")) {
            predicate = cb.like(cb.toString(patientRoot.get(searchedField)),search+"%");
        }

        criteriaQuery.select(cb.count(patientRoot)).where(predicate);

        return em.createQuery(criteriaQuery).getSingleResult();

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
