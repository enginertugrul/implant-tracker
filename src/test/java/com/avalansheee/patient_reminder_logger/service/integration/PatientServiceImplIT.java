package com.avalansheee.patient_reminder_logger.service.integration;

import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.repository.patient.PatientRepositoryImpl;
import com.avalansheee.patient_reminder_logger.service.patient.PatientServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PatientServiceImplIT {

    private static EntityManagerFactory emf;
    private static IPatientRepository patientRepository;
    private static PatientServiceImpl patientService;

    private final String defaultFullName = "John Doe";
    private final String defaultCitizenNumber = "123456789";


    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        patientRepository = new PatientRepositoryImpl();
        patientService = new PatientServiceImpl(emf,patientRepository);
    }

    @AfterAll
    static void tearDownAfterClass() {
        if(emf != null) {
            emf.close();
        }
    }


    @BeforeEach
    void cleanDB() {
        EntityTransaction tx = null;
        try(EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.createQuery("DELETE FROM Patient p").executeUpdate();
            tx.commit();
        }catch (RuntimeException re){
            if(tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw re;
        }
    }


    @Test
    void create_getById_delete_count() {

        long numberOfPatients = 5;

        List<Patient> patientsOnDB = preparePatients(numberOfPatients);

        for (Patient patient : patientsOnDB) {
            PatientFormDTO dto = new PatientFormDTO(patient.getCitizenNumber().toString(),patient.getFullName(),patient.getPhoneNumber().toString());
            assertThatNoException().isThrownBy(()-> patientService.createPatient(dto));
        }

        long citizenIdToBeDeleted = patientsOnDB.getLast().getCitizenNumber();

        assertThat(patientService.getPatientId(citizenIdToBeDeleted)).isEqualTo(numberOfPatients);  // patient IDs are consecutive, thus last patient's cNumber has to return number of patients

        assertThatNoException().isThrownBy(()-> patientService.deletePatient(citizenIdToBeDeleted));
        numberOfPatients--;

        assertThat(patientService.getNumberOfPatients()).isEqualTo(numberOfPatients);


    }

    @Test
    void update_searchWithPagination() {

        // Preparing the DB
        long numberOfPatients = 22;

        for (Patient patient : preparePatients(numberOfPatients)) {
            PatientFormDTO dto = new PatientFormDTO(patient.getCitizenNumber().toString(),patient.getFullName(),patient.getPhoneNumber().toString());
            patientService.createPatient(dto);
        }


        int pageSize = 6;
        int pageCount = ((int)numberOfPatients/pageSize)+1;

        assertThat(patientService.getSearchResultCountForPagination(defaultFullName,true)).isEqualTo(numberOfPatients);
        assertThat(patientService.getSearchResultCountForPagination(defaultCitizenNumber,false)).isEqualTo(numberOfPatients);

        int currentPageNumber = 1;
        do {    // simulating the pagination

            List<PatientViewDTO> foundWithFullNameList = patientService.search(currentPageNumber,pageSize,defaultFullName,true);

            List<PatientViewDTO> foundWithCitizenNumberList = patientService.search(currentPageNumber,pageSize,defaultCitizenNumber,false);

            if (currentPageNumber < pageCount) {
                assertThat(foundWithFullNameList.size()).isEqualTo(pageSize);
                assertThat(foundWithCitizenNumberList.size()).isEqualTo(pageSize);
            } else { // the last page's size is going to be the leftover from the division
                assertThat(foundWithFullNameList.size()).isEqualTo(numberOfPatients%pageSize);
                assertThat(foundWithCitizenNumberList.size()).isEqualTo(numberOfPatients%pageSize);
            }


            currentPageNumber ++;
        } while (currentPageNumber < pageCount);

        assertThat(currentPageNumber).isEqualTo(pageCount);

    }


    @Test
    void createWithDuplicateCitizenNumber_update_search() {

        PatientFormDTO patientFormDTO = new PatientFormDTO("11223344556","Jack Brown","1386317593");
        patientService.createPatient(patientFormDTO);

        PatientFormDTO repeatedPatientFormDTO = new PatientFormDTO("11223344556","Jack Brown","1386317593");
        assertThatException().isThrownBy(()->patientService.createPatient(repeatedPatientFormDTO))
                .isExactlyInstanceOf(DuplicatePatientException.class);


        long initialCitizenNumber = Long.parseLong(patientFormDTO.getCitizenNumber());

        String updatedCitizenNumber = "11111111111";
        String updatedFullName = "John Doe";
        String updatedPhoneNumber = "1234567890";
        PatientFormDTO updatedFormDTO = new PatientFormDTO(updatedCitizenNumber,updatedFullName,updatedPhoneNumber);
        assertThatNoException().isThrownBy( ()-> patientService.updatePatient( updatedFormDTO , initialCitizenNumber));


        int expectedNumberOfPatients = 1;
        assertThat(patientService.getSearchResultCountForPagination("Jo",true)).isEqualTo(0);
        assertThat(patientService.getSearchResultCountForPagination("John",true)).isEqualTo(expectedNumberOfPatients);

        PatientViewDTO foundPatientView = patientService.search(1,4,"John",true).getFirst();
        assertThat(foundPatientView.getCitizenNumber().toString()).isEqualTo(updatedCitizenNumber);
        assertThat(foundPatientView.getFullName()).isEqualTo(updatedFullName);
        assertThat(foundPatientView.getPhoneNumber().toString()).isEqualTo(updatedPhoneNumber);


    }














    @Test
    void unexpectedExceptions() {

        EntityManagerFactory brokenEmf = Persistence.createEntityManagerFactory("broken");
        patientRepository = new PatientRepositoryImpl();
        PatientServiceImpl brokenService = new PatientServiceImpl(brokenEmf,patientRepository);

        brokenEmf.close();

        assertThatException().isThrownBy( ()-> brokenService.createPatient(null))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy( ()-> brokenService.deletePatient(null))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy( ()-> brokenService.updatePatient(null,0L))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy( brokenService :: getNumberOfPatients)
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy( ()-> brokenService.search(0,0,"asdf",false))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy( ()-> brokenService.getSearchResultCountForPagination("asdf",true))
                .isExactlyInstanceOf(ServiceException.class);

        assertThatException().isThrownBy( ()-> brokenService.getPatientId(null))
                .isExactlyInstanceOf(ServiceException.class);


    }




    List<Patient> preparePatients(long numberOfPatients) {

        if ( 0 < numberOfPatients && numberOfPatients < 100) {
            List<Patient> patients = new ArrayList<>();

            for (int i = 1; i <= numberOfPatients; i++) {

                String lastTwoDigits = i < 10 ? "0" + i : String.valueOf(i);
                Patient patient = new Patient(defaultCitizenNumber + lastTwoDigits, defaultFullName + lastTwoDigits, "11234567" + lastTwoDigits);

                try {
                    Field idField = Patient.class.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(patient, i);
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    throw new RuntimeException();
                }

                patients.add(patient);
            }
            return patients;
        }
        return null;
    }














}