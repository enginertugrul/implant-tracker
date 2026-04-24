package com.enginertugrul.implant_tracker.service.patient;


import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.exception.DuplicatePatientException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;
import com.enginertugrul.implant_tracker.model.entity.Patient;
import com.enginertugrul.implant_tracker.repository.patient.IPatientRepository;
import jakarta.persistence.NoResultException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PatientServiceImpl implements IPatientService {

    private final TransactionRunner txRunner;
    private final IPatientRepository patientRepository;

    public PatientServiceImpl(TransactionRunner txRunner, IPatientRepository patientRepository) {
        this.txRunner = txRunner;
        this.patientRepository = patientRepository;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);


    @Override
    public void createPatient(PatientFormDTO patientFormDTO) {

        try {
            txRunner.executeInTransaction( em-> {
                Patient newPatient = new Patient(patientFormDTO.getCitizenNumber(), patientFormDTO.getFullName(), patientFormDTO.getPhoneNumber());
                patientRepository.save(newPatient, em);
                em.flush();
                return null;
            });

            LOGGER.info("Patient: {} created successfully", patientFormDTO.getFullName());

        }catch(IllegalArgumentException ie){
            throw ie;
        } catch (ConstraintViolationException cve) {
            throw new DuplicatePatientException("TC kimlik numarası: ` " + patientFormDTO.getCitizenNumber() + " ` zaten kayıtlı.");
        }catch (RuntimeException re) {
            LOGGER.error("Failed to create a patient",re);
            throw new ServiceException("Hasta kaydedilirken");
        }

    }


    @Override
    public void deletePatient(long citizenNumber) {

        try {
            txRunner.executeInTransaction(em -> {
                Patient patientToBeDeleted = patientRepository.findByCitizenNumLazily(citizenNumber, em);
                patientRepository.delete(patientToBeDeleted, em);
                LOGGER.info("Patient: {} deleted successfully", patientToBeDeleted.getFullName());
                return null;
            });

        } catch (NoResultException nre) {
            LOGGER.warn("Attempted to delete nonexisting patient.", nre);
            throw new IllegalArgumentException(citizenNumber + " kimlik numarasına sahip hasta mevcut olmadığı için silinemez!");
        } catch (RuntimeException re) {
            LOGGER.error("Failed to delete patient ", re);
            throw new ServiceException("Hasta silinirken");
        }

    }

    @Override
    public void updatePatient(PatientFormDTO updatedPatientDTO,long prevCitizenNumber) {

        try {
            txRunner.executeInTransaction( em-> {

                Patient updatedPatient = patientRepository.findByCitizenNumLazily(prevCitizenNumber, em);
                updatedPatient.changePatientInfo(updatedPatientDTO.getCitizenNumber(), updatedPatientDTO.getFullName(), updatedPatientDTO.getPhoneNumber());
                patientRepository.update(updatedPatient, em);
                em.flush(); // Force Hibernate to execute the update immediately to catch any constraint violations

                return null;
            });


        } catch (IllegalArgumentException ie) {
            throw ie;
        } catch (ConstraintViolationException cve) {
            throw new DuplicatePatientException("TC kimlik numarası: ` " + updatedPatientDTO.getCitizenNumber() + " ` zaten kayıtlı.");
        } catch (RuntimeException re) {
            LOGGER.error("Failed to update patient " , re);
            throw new ServiceException("Hasta güncelleme işlemi esnasında");
        }

    }

    @Override
    public Long getNumberOfPatients() {
        try {
            return txRunner.executeReadOnly(patientRepository::count);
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
        try {
            return txRunner.executeReadOnly( em -> patientRepository.findByFieldPaginated(pageIndex,pageSize,search,searchedField,em)
                .stream()
                .map(patient ->
                new PatientViewDTO(patient.getFullName(),
                        patient.getCitizenNumber(),
                        patient.getPhoneNumber())).toList()
            );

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
        try {
            String searchedField = searchForFullName ? "fullName" : "citizenNumber";
            return txRunner.executeReadOnly(em ->
                    patientRepository.countSearchResults(search, searchedField, em) );

        } catch (RuntimeException re) {
            LOGGER.error("Failed to count searched patients" , re);
            throw new ServiceException("Hasta arama sonuçları sayılırken");
        }
    }

    @Override
    public int getPatientIdByCitizenNumber(long citizenNumber) {
        try  {
            return txRunner.executeReadOnly( em->
                    patientRepository.findByCitizenNumLazily(citizenNumber,em).getId() );

        } catch (RuntimeException re) {
            LOGGER.error("Failed to obtain patientId by CitizenNumber" , re);
            throw new ServiceException("Hasta yüklenirken");
        }
    }
}
