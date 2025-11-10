package com.avalansheee.patient_reminder_logger.repository;


import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.repository.patient.PatientRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PatientRepositoryImplIT {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private EntityTransaction tx;

    private IPatientRepository patientRepository;

    private final String defaultFullName = "John Doe";
    private final String defaultCitizenNumber = "123456789";

    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
    }

    @AfterAll
    static void closeTest() {
        if (emf != null) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
        tx = em.getTransaction();
        patientRepository = new PatientRepositoryImpl();
        tx.begin();
    }

    @AfterEach
    void tearDown() {
        if (em != null && em.isOpen()) {
            em.createQuery("""
                DELETE FROM Patient p""").executeUpdate();
            tx.commit();
            em.close();
        }
        if (tx != null && tx.isActive()) {
            tx.rollback();
        }

    }


    List<Patient> preparePatients(int numberOfPatients) {
        List<Patient> patients = new ArrayList<>();

        for (int i = 1; i <= numberOfPatients; i++) {
            String lastTwoDigits = i < 10 ? "0" + i : String.valueOf(i);
            Patient patient = new Patient(defaultCitizenNumber + lastTwoDigits, defaultFullName + lastTwoDigits, "11234567" + lastTwoDigits);
            patients.add(patient);
        }
        return patients;
    }


    @Test
    void save_find_delete_count() {

        List<Patient> patients = preparePatients(5);
        for (Patient patient : patients) {
            assertThatNoException().isThrownBy(() -> patientRepository.save(patient, em));
        }
        Long citizenNumberOfPatientToBeDeleted = patients.get(2).getCitizenNumber();
        Patient toBeDeleted = patientRepository.findByCitizenNumLazily(citizenNumberOfPatientToBeDeleted, em);
        assertThat(toBeDeleted).isNotNull();
        assertThatNoException().isThrownBy(() -> patientRepository.delete(toBeDeleted, em));
        assertThat(patientRepository.count(em)).isEqualTo(4);

    }









    @Test
    void count_and_searchWithPagination() {


        int numberOfPatients = 22;

        List<Patient> patients = preparePatients(numberOfPatients);
        for (Patient patient : patients) {
            patientRepository.save(patient, em);
        }


        int pageSize = 10;
        int pageCount = ( numberOfPatients / pageSize) + 1;


        String searchedCitizenNumber = this.defaultCitizenNumber;
        String searchCitizenField = "citizenNumber";
        assertThat(patientRepository.countSearchResults(searchedCitizenNumber, searchCitizenField, em)).isEqualTo(numberOfPatients);
        List<Patient> paginatedByCitizenNumberPatientsList;

        String searchedFullName =this.defaultFullName;
        String searchNameField = "fullName";
        assertThat(patientRepository.countSearchResults(searchedFullName, searchNameField, em)).isEqualTo(numberOfPatients);
        List<Patient> paginatedByFullNamePatientsList;


        int currentPageNumber = 1;
        do {
            paginatedByCitizenNumberPatientsList = patientRepository.findByFieldPaginated(currentPageNumber, pageSize, searchedCitizenNumber, searchCitizenField, em);
            paginatedByFullNamePatientsList = patientRepository.findByFieldPaginated(currentPageNumber, pageSize, searchedFullName, searchNameField, em);

            if (currentPageNumber < pageCount) {
                assertThat(paginatedByCitizenNumberPatientsList.size()).isEqualTo(pageSize);
                assertThat(paginatedByFullNamePatientsList.size()).isEqualTo(pageSize);
            } else {
                assertThat(paginatedByCitizenNumberPatientsList.size()).isEqualTo(numberOfPatients%pageSize);
                assertThat(paginatedByFullNamePatientsList.size()).isEqualTo(numberOfPatients%pageSize);
            }
            currentPageNumber++;
        } while (currentPageNumber < pageCount);


        assertThat(currentPageNumber).isEqualTo(pageCount);


    }


    @Test
    void count_findWithPagination_shouldThrowException() {

        for (Patient patient : preparePatients(4)) {
            patientRepository.save(patient, em);
        }

        assertThatException().isThrownBy(() -> patientRepository.countSearchResults("willThrow","exception",em))
                .isExactlyInstanceOf(RuntimeException.class);

        assertThatException().isThrownBy(() -> patientRepository.findByFieldPaginated(2,3,"willThrow","exception",em))
                .isExactlyInstanceOf(RuntimeException.class);

    }




}