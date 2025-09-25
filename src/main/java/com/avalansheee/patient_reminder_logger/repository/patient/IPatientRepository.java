package com.avalansheee.patient_reminder_logger.repository.patient;


import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import jakarta.persistence.EntityManager;
import java.util.List;

public interface IPatientRepository {

    void save(Patient patient, EntityManager em);
    void delete(int id, EntityManager em);
    void update(Patient updatedPatient, EntityManager em);
    Long count(EntityManager em);
    Patient findByCitizenNumber(Long citizenNumber, EntityManager em);
    Patient findById(int id, EntityManager em);
    long countSearchResults(String search,String searchedField ,EntityManager em);

    List<Patient> findByFieldPaginated(int pageIndex, int pageSize, String search, String searchedField, EntityManager em);


}
