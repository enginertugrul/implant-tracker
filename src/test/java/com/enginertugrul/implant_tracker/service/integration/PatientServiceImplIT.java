package com.enginertugrul.implant_tracker.service.integration;


import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.exception.DuplicatePatientException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;
import com.enginertugrul.implant_tracker.repository.patient.IPatientRepository;
import com.enginertugrul.implant_tracker.repository.patient.PatientRepositoryImpl;
import com.enginertugrul.implant_tracker.service.patient.PatientServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PatientServiceImplIT {


    private static EntityManagerFactory emf;
    private static IPatientRepository patientRepository;

    private PatientServiceImpl brokenService;
    private static PatientServiceImpl underTest;


    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        TransactionRunner txRunner = new TransactionRunner(emf);

        patientRepository = new PatientRepositoryImpl();
        underTest = new PatientServiceImpl(txRunner, patientRepository);
    }


    @AfterAll
    static void tearDownAfterClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }



    @AfterEach
    void tearDown() {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.createQuery("DELETE FROM Appointment a").executeUpdate();
            em.createQuery("DELETE FROM Patient p").executeUpdate();
            tx.commit();
        } catch (RuntimeException re) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw re;
        }
    }

    @Nested
    @DisplayName("Create Patient Tests")
    class CreatePatientTests {


        @Test
        @DisplayName("Should create patient with valid data")
        void shouldCreatePatient() {

            // Given
            PatientFormDTO patientFormDTO = new PatientFormDTO("12345678901","John Doe","1234567890");

            // When
            underTest.createPatient(patientFormDTO);

            // Then
            long patientCount = underTest.getNumberOfPatients();
            assertThat(patientCount).isEqualTo(1L);

        }

        @Test
        @DisplayName("Should throw ConstraintViolationException when citizenNumber already exists in DB")
        void shouldThrowDuplicatePatientException() {

            // Given
            PatientFormDTO patientFormDTO = new PatientFormDTO("12345678901","John Doe","1234567890");
            PatientFormDTO duplicatedDTO = new PatientFormDTO("12345678901","Jack Smith","9876543210");

            // When
            underTest.createPatient(patientFormDTO);

            // Then
            assertThatExceptionOfType(DuplicatePatientException.class)
                    .isThrownBy( ()-> underTest.createPatient(duplicatedDTO));

        }

        @Test
        @DisplayName("Should throw IllegalArgumentException from entity validation")
        void shouldThrowIllegalArgumentException() {

            // Given
            PatientFormDTO invalidDTO = new PatientFormDTO("012345","John Doe","1234567890");

            // Then
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.createPatient(invalidDTO));

        }


        @Test
        @DisplayName("Should throw ServiceException when database error occurs during creation")
        void shouldThrowServiceException() {

            // Given
            PatientFormDTO patientFormDTO = new PatientFormDTO("12345678901","John Doe","1234567890");
            PatientServiceImpl brokenService = createBrokenService();

            // Then
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( ()-> brokenService.createPatient(patientFormDTO));

        }


    }


    @Nested
    @DisplayName("Delete Patient Tests")
    class DeletePatientTests {

        @Test
        @DisplayName("Should delete an existing patient")
        void shouldDeletePatient() {

            // Given
            Long citizenNumber = 12345678901L;
            PatientFormDTO patientFormDTO = new PatientFormDTO(citizenNumber.toString(),"John Doe","1234567890");
            underTest.createPatient(patientFormDTO);

            // When
            underTest.deletePatient(citizenNumber);

            // Then
            assertThat(underTest.getNumberOfPatients()).isZero();

        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when citizenNumber is invalid / nonexistent")
        void shouldThrowException_whenInvalidCitizenNumber() {

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.deletePatient(99999999999L));

        }


        @Test
        @DisplayName("Should throw ServiceException when database error occurs during deletion")
        void shouldThrowServiceException() {

            // Given
            Long citizenNumber = 12345678901L;
            PatientFormDTO patientFormDTO = new PatientFormDTO(citizenNumber.toString(),"John Doe","1234567890");
            underTest.createPatient(patientFormDTO);

            // When
            PatientServiceImpl brokenService = createBrokenService();


            // Then
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( () -> brokenService.deletePatient(citizenNumber));

            assertThat(underTest.getNumberOfPatients()).isOne();

        }


    }




    @Nested
    @DisplayName("Update Patient Tests")
    class UpdatePatientTests {


        @Test
        @DisplayName("Should update the patient fields")
        void shouldUpdatePatient() {

            // Given
            long initialCitizenNumber = 12345678901L;
            PatientFormDTO patientFormDTO = new PatientFormDTO(Long.toString(initialCitizenNumber),"Will Smith","1234567890");
            underTest.createPatient(patientFormDTO);

            // When
            PatientFormDTO updated = new PatientFormDTO("11111222223","William Smith","1234567899");
            underTest.updatePatient(updated,initialCitizenNumber);


            // Then
            PatientViewDTO foundDTO = underTest.search(1,1,"William",true).getFirst();
            assertThat(foundDTO.getFullName()).isEqualTo("William Smith");
            assertThat(foundDTO.getCitizenNumber()).isEqualTo(11111222223L);
            assertThat(foundDTO.getPhoneNumber()).isEqualTo(1234567899L);

        }


        @Test
        @DisplayName("Should throw ServiceException when no such prevCitizenNumber in DB")
        void shouldThrowException_whenInvalidPrevCitizenNumber() {

            // Given
            long prevCitizenNumberThatDoesntExist = 12345678902L;
            PatientFormDTO updatedDTO = new PatientFormDTO("12345678901","Will Smith","1234567890");

            // Then
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.updatePatient(updatedDTO,prevCitizenNumberThatDoesntExist));

        }


        @Test
        @DisplayName("Should throw IllegalArgumentException from entity validation while updating")
        void shouldThrowException_whenInvalidUpdateForm() {

            // Given
            long initialCitizenNumber = 12345678901L;
            PatientFormDTO patientFormDTO = new PatientFormDTO(Long.toString(initialCitizenNumber),"John Doe","1234567890");
            underTest.createPatient(patientFormDTO);
            PatientFormDTO updatedDTO = new PatientFormDTO("11","John Doe","1234567890");

            // Then
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.updatePatient(updatedDTO,initialCitizenNumber));

        }


        @Test
        @DisplayName("Should throw DuplicatePatientException when updated citizenNumber already exists in the DB")
        void shouldThrowException_whenUpdatedCitizenNumberAlreadyExists() {

            // Given
            long initialCitizenNumberOfFirstPatient = 12345678901L;
            PatientFormDTO firstPatientFormDTO = new PatientFormDTO(Long.toString(initialCitizenNumberOfFirstPatient),"John Doe","1234567890");
            underTest.createPatient(firstPatientFormDTO);

            long initialCitizenNumberOfSecondPatient = 12345678902L;
            PatientFormDTO secondPatientFormDTO = new PatientFormDTO(Long.toString(initialCitizenNumberOfSecondPatient),"Jane Doe","1234567890");
            underTest.createPatient(secondPatientFormDTO);

            PatientFormDTO updatedSecondPatient = new PatientFormDTO(Long.toString(initialCitizenNumberOfFirstPatient),"Jane Doe", "1234567890");
            assertThatExceptionOfType(DuplicatePatientException.class)
                    .isThrownBy( ()-> underTest.updatePatient(updatedSecondPatient,initialCitizenNumberOfSecondPatient));


        }


        @Test
        @DisplayName("Should throw ServiceException when database error occurs during deletion")
        void shouldThrowServiceException() {

            // Given
            long initialCitizenNumber = 12345678901L;
            PatientFormDTO patientFormDTO = new PatientFormDTO(Long.toString(initialCitizenNumber),"Will Smith","1234567890");
            underTest.createPatient(patientFormDTO);

            PatientFormDTO updatedDTO = new PatientFormDTO("11","John Doe","1234567890");

            brokenService = createBrokenService();

            // Then
            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( ()-> brokenService.updatePatient(updatedDTO,initialCitizenNumber));


        }



    }



    @Nested
    @DisplayName("Count Patient Tests")
    class CountPatientTests {


        @Test
        @DisplayName("Should return correct number of patients")
        void shouldCountPatient() {

            PatientFormDTO p1 = new PatientFormDTO("11111222223","William Smith1","1234567899");
            underTest.createPatient(p1);
            PatientFormDTO p2 = new PatientFormDTO("11111222224","William Smith2","1234567899");
            underTest.createPatient(p2);
            PatientFormDTO p3 = new PatientFormDTO("11111222225","William Smith3","1234567899");
            underTest.createPatient(p3);

            assertThat(underTest.getNumberOfPatients()).isEqualTo(3L);

        }


        @Test
        @DisplayName("Should return 0 when there is no patient on DB")
        void shouldReturnZero_whenNoPatients() {
            assertThat(underTest.getNumberOfPatients()).isZero();
        }


        @Test
        @DisplayName("Should throw ServiceException when database error occurs during counting")
        void shouldThrowServiceException() {

            brokenService = createBrokenService();

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( ()-> brokenService.getNumberOfPatients());

        }


    }



    @Nested
    @DisplayName("Patient Search And Pagination Tests")
    class PatientSearchAndPaginationTests {


        @Test
        @DisplayName("Should return list of patients with pagination for the fullName search input")
        void shouldReturnPatients_whenSearchedForFullName() {

            // Given
            int numberOfPatients = 9;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }

            // When
            List<PatientViewDTO> firstPage = underTest.search(1,4,"John",true);
            List<PatientViewDTO> secondPage = underTest.search(2,4,"John",true);
            List<PatientViewDTO> thirdPage = underTest.search(3,4,"John",true);

            // Then
            assertThat(firstPage).hasSize(4);
            assertThat(firstPage).extracting(PatientViewDTO::getFullName).containsExactly("John Doe1","John Doe2","John Doe3","John Doe4");

            assertThat(secondPage).hasSize(4);
            assertThat(secondPage).extracting(PatientViewDTO::getFullName).containsExactly("John Doe5","John Doe6","John Doe7","John Doe8");

            assertThat(thirdPage).hasSize(1);
            assertThat(thirdPage).extracting(PatientViewDTO::getFullName).containsExactly("John Doe9");


        }


        @Test
        @DisplayName("Should return list of patient pagination result for searching by fullName that contains searched value")
        void shouldReturnPatients_whenInputContainsSearchedValueForFullName() {

            // Given
            int numberOfPatients = 9;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }

            // When
            List<PatientViewDTO> searchResultsList = underTest.search(1,numberOfPatients,"Doe",true);

            // Then
            assertThat(searchResultsList).hasSize(numberOfPatients);


        }



        @Test
        @DisplayName("Should return list of patients with pagination for the fullName search input")
        void shouldReturnPatientsWithPaginationForCitizenNumber() {

            // Given
            int numberOfPatients = 9;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }

            // When
            List<PatientViewDTO> firstPage = underTest.search(1,4,"1234",false);
            List<PatientViewDTO> secondPage = underTest.search(2,4,"1234",false);
            List<PatientViewDTO> thirdPage = underTest.search(3,4,"1234",false);

            // Then
            assertThat(firstPage).hasSize(4);
            assertThat(firstPage).extracting(PatientViewDTO::getCitizenNumber).containsExactly(12345678901L,12345678902L,12345678903L,12345678904L);

            assertThat(secondPage).hasSize(4);
            assertThat(secondPage).extracting(PatientViewDTO::getCitizenNumber).containsExactly(12345678905L,12345678906L,12345678907L,12345678908L);

            assertThat(thirdPage).hasSize(1);
            assertThat(thirdPage).extracting(PatientViewDTO::getCitizenNumber).containsExactly(12345678909L);

        }


        @Test
        @DisplayName("Should return empty list of PatientViewDTO's when page index exceed available data")
        void shouldReturnEmptyListWhenPageIndexExceedsData() {


            // Given
            int numberOfPatients = 5;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }


            //  When
            List<PatientViewDTO> firstPage = underTest.search(1,4,"1234",false);
            List<PatientViewDTO> thirdPage = underTest.search(3,4,"1234",false);


            // Then
            assertThat(firstPage).hasSize(4);
            assertThat(thirdPage).isEmpty();



        }


        @Test
        @DisplayName("Should return empty list of PatientViewDTO's for the unmatched search")
        void shouldReturnEmptyListOfPatientViewDTO() {
            List<PatientViewDTO> foundPatients = underTest.search(1,4,"1234",false);
            assertThat(foundPatients).isEmpty();
        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when pageIndex parameter is invalid")
        void shouldThrowServiceException_whenInvalidPageIndex() {

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.search(0,4,"Name",true));

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.search(-1,4,"Name",true));

        }



        @Test
        @DisplayName("Should throw IllegalArgumentException when pageSize parameter is invalid")
        void shouldThrowServiceException_whenInvalidPageSize() {

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.search(1,0,"Name",true));

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.search(1,-1,"Name",true));

        }



        @Test
        @DisplayName("Should throw ServiceException when database error occurs on search")
        void shouldThrowServiceException() {

            brokenService = createBrokenService();

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( ()-> brokenService.search(1,3,"Name",true));

        }


    }


    @Nested
    @DisplayName("Patient Count For Pagination Tests")
    class PatientCountForPaginationTests {


        @Test
        @DisplayName("Should count patient pagination result for searching by fullName")
        void shouldCount_whenSearchedByFullName() {

            // Given
            int numberOfPatients = 7;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }


            // When
            long patientSearchResultCount = underTest.getSearchResultCountForPagination("John",true);

            // Then
            assertThat(patientSearchResultCount).isEqualTo(numberOfPatients);


        }

        @Test
        @DisplayName("Should count patient pagination result for searching by fullName that contains searched value")
        void shouldCount_whenInputContainsSearchedValueForFullName() {

            // Given
            int numberOfPatients = 7;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }

            // When
            long patientSearchResultCount = underTest.getSearchResultCountForPagination("Doe",true);

            // Then
            assertThat(patientSearchResultCount).isEqualTo(numberOfPatients);

        }


        @Test
        @DisplayName("Should count patient pagination result for searching by citizenNumber")
        void shouldCountPatientPaginationResultForSearchByCitizenNumber() {

            // Given
            int numberOfPatients = 5;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }


            // When
            long patientSearchResultCount = underTest.getSearchResultCountForPagination("12345",false);

            // Then
            assertThat(patientSearchResultCount).isEqualTo(numberOfPatients);

        }


        @Test
        @DisplayName("Should return 0 when the length of an search input is less than 3")
        void shouldReturnZero_whenSearchLengthInsufficient() {

            // Given
            int numberOfPatients = 3;
            for (int i = 1; i <= numberOfPatients; i++) {
                PatientFormDTO dto = new PatientFormDTO("1234567890"+i,"John Doe"+i,"1234567890");
                underTest.createPatient(dto);
            }

            // When
            long patientSearchResultCount = underTest.getSearchResultCountForPagination("Jo",true);

            // Then
            assertThat(patientSearchResultCount).isZero();

        }


        @Test
        @DisplayName("Should wrap exception in ServiceException during count query for search pagination")
        void shouldThrowServiceException() {

            brokenService = createBrokenService();

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( ()-> brokenService.getSearchResultCountForPagination("Name",true));

        }



    }



    @Nested
    @DisplayName("Integration Scenario Tests")
    class IntegrationScenarioTests {


        @Test
        @DisplayName("Complete flow for patient")
        void shouldHandleFlowForPatient() {

            PatientFormDTO p1 = new PatientFormDTO("12345678901","John Doe","1234567890");
            PatientFormDTO p2 = new PatientFormDTO("12345678902","John Smith","1234567890");
            PatientFormDTO p3 = new PatientFormDTO("12345678903","John Brown","1234567890");
            PatientFormDTO p4 = new PatientFormDTO("12345678904","Jane Doe","1234567890");
            PatientFormDTO p5 = new PatientFormDTO("12345678905","Will Smith","1234567890");

            underTest.createPatient(p1);
            underTest.createPatient(p2);
            underTest.createPatient(p3);
            underTest.createPatient(p4);
            underTest.createPatient(p5);

            assertThat(underTest.getNumberOfPatients()).isEqualTo(5);





            long searchResultCount = underTest.getSearchResultCountForPagination("Joh",true);
            assertThat(searchResultCount).isEqualTo(3);




            PatientFormDTO p4updated = new PatientFormDTO("12345678904","Jane Smith","1234567890");
            underTest.updatePatient(p4updated,12345678904L);

            List<PatientViewDTO> searchResultsList = underTest.search(1,3,"Smith",true);
            assertThat(searchResultsList).hasSize(3);



            underTest.deletePatient(12345678901L);
            assertThat(underTest.getNumberOfPatients()).isEqualTo(4L);


        }




    }








    PatientServiceImpl createBrokenService() {
        EntityManagerFactory brokenEmf = Persistence.createEntityManagerFactory("broken");
        TransactionRunner brokenTxRunner = new TransactionRunner(brokenEmf);
        brokenEmf.close();
        return new PatientServiceImpl(brokenTxRunner, patientRepository);
    }









}