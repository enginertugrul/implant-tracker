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



/**
 * Implements the {@link IPatientService} contract for patient registration, updates, deletion, counting, and search operations.
 *
 * <p>Coordinates transactional boundaries through {@link com.enginertugrul.implant_tracker.transaction.TransactionRunner}
 * and delegates persistence operations to {@link com.enginertugrul.implant_tracker.repository.patient.IPatientRepository},
 * translating persistence-layer uniqueness violations into {@link com.enginertugrul.implant_tracker.exception.DuplicatePatientException}
 * and unexpected failures into {@link com.enginertugrul.implant_tracker.exception.ServiceException} in line with the
 * service contract.
 *
 * <p>Builds view projections such as {@link com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO} from
 * {@link com.enginertugrul.implant_tracker.model.entity.Patient} data.
 *
 * @implNote The implementation runs repository calls inside {@code TransactionRunner} callbacks, uses read-only transactions
 *           where appropriate, and logs operational outcomes with {@link org.slf4j.Logger}.
 * @see IPatientService
 * @see com.enginertugrul.implant_tracker.repository.patient.IPatientRepository
 * @see com.enginertugrul.implant_tracker.transaction.TransactionRunner
 * @see com.enginertugrul.implant_tracker.model.entity.Patient
 */
public class PatientServiceImpl implements IPatientService {


    private final TransactionRunner txRunner;
    private final IPatientRepository patientRepository;


    public PatientServiceImpl(TransactionRunner txRunner, IPatientRepository patientRepository) {
        this.txRunner = txRunner;
        this.patientRepository = patientRepository;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);



    /**
     * {@inheritDoc}
     */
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



    /**
     * {@inheritDoc}
     */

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
            throw new IllegalArgumentException(citizenNumber + " kimlik numarasına sahip hasta, mevcut olmadığı için silinemez!");
        } catch (RuntimeException re) {
            LOGGER.error("Failed to delete patient ", re);
            throw new ServiceException("Hasta silinirken");
        }

    }



    /**
     * {@inheritDoc}
     */

    @Override
    public void updatePatient(PatientFormDTO updatedPatientDTO,long prevCitizenNumber) {

        try {
            txRunner.executeInTransaction(em -> {

                Patient updatedPatient = patientRepository.findByCitizenNumLazily(prevCitizenNumber, em);
                updatedPatient.modifyPatientFields(updatedPatientDTO.getCitizenNumber(), updatedPatientDTO.getFullName(), updatedPatientDTO.getPhoneNumber());
                patientRepository.update(updatedPatient, em);
                em.flush(); // Force Hibernate to execute the update immediately to catch any constraint violations

                return null;
            });


        } catch (NoResultException nre) {
            LOGGER.warn("Attempted to update nonexisting patient.", nre);
            throw new IllegalArgumentException( prevCitizenNumber + " kimlik numarasına sahip hasta, mevcut olmadığı için güncellenemez!");
        } catch (IllegalArgumentException ie) {
            throw ie;
        } catch (ConstraintViolationException cve) {
            throw new DuplicatePatientException("TC kimlik numarası: ` " + updatedPatientDTO.getCitizenNumber() + " ` zaten kayıtlı.");
        } catch (RuntimeException re) {
            LOGGER.error("Failed to update patient ", re);
            throw new ServiceException("Hasta güncelleme işlemi esnasında");
        }

    }



    /**
     * {@inheritDoc}
     */

    @Override
    public Long getNumberOfPatients() {
        try {
            return txRunner.executeReadOnly(patientRepository::count);
        }catch (RuntimeException re){
            LOGGER.error("Failed to count patients " , re);
            throw new ServiceException("Hasta sayısı yüklenirken");
        }
    }



    /**
     * {@inheritDoc}
     */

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



    /**
     * {@inheritDoc}
     */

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



    /**
     * {@inheritDoc}
     */

    @Override
    public int getPatientIdByCitizenNumber(long citizenNumber) {
        try {
            return txRunner.executeReadOnly(em ->
                    patientRepository.findByCitizenNumLazily(citizenNumber, em).getId());

        } catch (NoResultException nre) {
            LOGGER.warn("Patient id with citizen number : {} not found ",citizenNumber, nre);
            throw new IllegalArgumentException(citizenNumber + " kimlik numarasına sahip hasta bulunamadı.");
        } catch (RuntimeException re) {
            LOGGER.error("Failed to obtain patientId by CitizenNumber", re);
            throw new ServiceException("Hasta yüklenirken");
        }
    }
}
