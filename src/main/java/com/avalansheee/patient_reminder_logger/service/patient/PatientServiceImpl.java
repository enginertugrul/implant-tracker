package com.avalansheee.patient_reminder_logger.service.patient;


import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.RollbackException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PatientServiceImpl implements IPatientService {

    private final EntityManagerFactory emf;
    private final IPatientRepository patientRepository;

    public PatientServiceImpl(EntityManagerFactory emf, IPatientRepository patientRepository) {
        this.emf = emf;
        this.patientRepository = patientRepository;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);


    @Override
    public void createPatient(PatientFormDTO patientFormDTO) {

        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {

            tx = em.getTransaction();
            tx.begin();
            Patient newPatient = new Patient(patientFormDTO.getCitizenNumber(), patientFormDTO.getFullName(), patientFormDTO.getPhoneNumber());

            patientRepository.save(newPatient, em);
            tx.commit();
            LOGGER.info("Patient: {} created successfully", patientFormDTO.getFullName());
        }catch(IllegalArgumentException ie){
            throw ie;
        } catch (ConstraintViolationException cve) {
            throw new DuplicatePatientException("TC kimlik numarası: ` " + patientFormDTO.getCitizenNumber() + " ` zaten kayıtlı.");
        }catch (RuntimeException re) {
            LOGGER.error("Failed to create a patient",re);
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Hasta kaydedilirken");
        }

    }


    @Override
    public void deletePatient(Long citizenNumber) {

        EntityTransaction tx = null;
        try(EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            Patient patientToBeDeleted = patientRepository.findByCitizenNumLazily(citizenNumber,em);
            patientRepository.delete(patientToBeDeleted,em);
            tx.commit();
            LOGGER.info("Patient: {} deleted successfully", patientToBeDeleted.getFullName());
        }catch(RuntimeException re){
            LOGGER.error("Failed to delete patient " , re);
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Hasta silinirken");
        }

    }

    @Override
    public void updatePatient(PatientFormDTO updatedPatientDTO,long prevCitizenNumber) {

        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Patient updatedPatient = patientRepository.findByCitizenNumLazily(prevCitizenNumber, em);
            updatedPatient.changePatientInfo(updatedPatientDTO.getCitizenNumber(), updatedPatientDTO.getFullName(), updatedPatientDTO.getPhoneNumber());

            patientRepository.update(updatedPatient, em);
            tx.commit();

        } catch (IllegalArgumentException ie) {
            throw ie;
        } catch (RollbackException cve) {
            throw new DuplicatePatientException("TC kimlik numarası: ` " + updatedPatientDTO.getCitizenNumber() + " ` zaten kayıtlı.");
        } catch (RuntimeException re) {
            LOGGER.error("Failed to update patient " , re);
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Hasta güncelleme işlemi esnasında");
        }

    }

    @Override
    public Long getNumberOfPatients() {
        try(EntityManager em = emf.createEntityManager()) {
            return patientRepository.count(em);
        }catch (RuntimeException re){
            LOGGER.error("Failed to count patients " , re);
            throw new ServiceException("Hasta sayısı yüklenirken");
        }
    }


    @Override
    public List<PatientViewDTO> search(int pageIndex, int pageSize, String search, boolean searchForFullName) {

        if(pageIndex < 1) {
            LOGGER.warn("pageIndex parameter is smaller than 1 while getting patients on search");
            throw new IllegalArgumentException("Sayfa numarası 1'den küçük olamaz!");
        }

        if(pageSize < 1) {
            LOGGER.warn("pageSize parameter is smaller than 1 while getting patients on search");
            throw new IllegalArgumentException("Sayfa boyutu 1'den küçük olamaz!");
        }

        String searchedField = searchForFullName ? "fullName" : "citizenNumber";
        try(EntityManager em = emf.createEntityManager()) {
            return patientRepository.findByFieldPaginated(pageIndex,pageSize,search,searchedField,em).stream().map(patient ->
                    new PatientViewDTO(patient.getFullName(),
                            patient.getCitizenNumber(),
                            patient.getPhoneNumber())).toList();
        }catch(RuntimeException re){
            LOGGER.error("Failed to search patients " , re);
            throw new ServiceException("Hasta arama sonuçları yüklenirken");
        }

    }

    @Override
    public long getSearchResultCountForPagination(String search, boolean searchForFullName) {
        if(search.length() < 3) {
            return 0;
        }
        try (EntityManager em = emf.createEntityManager()) {
            String searchedField = searchForFullName ? "fullName" : "citizenNumber";
            return patientRepository.countSearchResults(search, searchedField, em);
        } catch (RuntimeException re) {
            LOGGER.error("Failed to count searched patients" , re);
            throw new ServiceException("Hasta arama sonuçları sayılırken");
        }
    }

    @Override
    public int getPatientIdByCitizenNumber(Long citizenNumber) {
        try (EntityManager em = emf.createEntityManager()) {
            return patientRepository.findByCitizenNumLazily(citizenNumber,em).getId();
        } catch (RuntimeException re) {
            LOGGER.error("Failed to obtain patientId by CitizenNumber" , re);
            throw new ServiceException("Hasta yüklenirken");
        }
    }
}
