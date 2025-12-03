package com.avalansheee.patient_reminder_logger.repository;

import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.patient.PatientRepositoryImpl;
import jakarta.persistence.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;


import static org.assertj.core.api.Assertions.*;

class PatientRepositoryImplIT {



    private static EntityManagerFactory emf;
    private static PatientRepositoryImpl underTest;


    private EntityManager em;
    private EntityTransaction tx;


    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        underTest = new PatientRepositoryImpl();
    }


    @AfterAll
    static void tearDownAfterClass() {

        if (emf != null && emf.isOpen()) {
            emf.close();
        }

    }


    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
        tx = em.getTransaction();
        tx.begin();
    }



    @AfterEach
    void tearDown() {

        if (tx != null && tx.isActive()) {
            tx.rollback();
        }
        if (em != null && em.isOpen()) {
            em.close();
        }

    }






    @Nested
    @DisplayName("Save Patient Tests")
    class SavePatientTests {

        @Test
        @DisplayName("Should establish bidirectional relationship with Appointment")
        void shouldEstablishBidirectionalRelationship() {

            //Given
            Patient patient = new Patient("12345678901","John Doe","1234567890");
            underTest.save(patient,em);
            Appointment appointment = new Appointment("First consultation", LocalDate.now(),"Doctor X", "Brand X",false,LocalDate.now().plusDays(45),patient );
            em.persist(appointment);
            em.flush();


            //When
            em.clear();


            //Then
            Appointment reloadedAppointment = em.find(Appointment.class,appointment.getId());
            assertThat(reloadedAppointment.getPatient().getCitizenNumber()).isEqualTo(Long.parseLong("12345678901"));


        }


    }



    @Nested
    @DisplayName("Delete Tests")
    class DeleteTests {


        @Test
        @DisplayName("Should delete associated appointments when owner patient removed")
        void shouldDeleteWithCascade() {


            // Given
            Patient patient = new Patient("12345678901","John Doe", "1234567890");
            em.persist(patient);

            Appointment a1 = new Appointment("First consultation", LocalDate.now(),"Doctor X", "Brand X",false,LocalDate.now().plusDays(45),patient );
            em.persist(a1);
            Appointment a2 = new Appointment("Second consultation", LocalDate.now(),"Doctor X", "Brand X",false,LocalDate.now().plusDays(45),patient );
            em.persist(a2);
            Appointment a3 = new Appointment("Third consultation", LocalDate.now(),"Doctor X", "Brand X",false,LocalDate.now().plusDays(45),patient );
            em.persist(a3);

            int a1Id = a1.getId();
            int a2Id = a2.getId();
            int a3Id = a3.getId();

            em.flush();


            // When
            em.clear();
            Patient reloadedPatient = em.find(Patient.class,patient.getId());
            underTest.delete(reloadedPatient,em);
            em.flush();


            // Then
            assertThat(em.find(Patient.class,reloadedPatient.getId())).isNull();
            assertThat(em.find(Appointment.class,a1Id)).isNull();
            assertThat(em.find(Appointment.class,a2Id)).isNull();
            assertThat(em.find(Appointment.class,a3Id)).isNull();


        }


    }








    @Nested
    @DisplayName("Count Patient Tests")
    class CountPatientTests {


        @Test
        @DisplayName("Should return 0 when there is no patient")
        void shouldReturnZero_whenNoPatient() {
            long patientCount = underTest.count(em);
            assertThat(patientCount).isEqualTo(0);
        }

        @Test
        @DisplayName("Should count the patients")
        void shouldCountPatients() {

            // Given
            Patient p1 = new Patient("12345678901","John Doe","1234567890");
            em.persist(p1);
            Patient p2 = new Patient("12345678902","Mike Brown","1234567892");
            em.persist(p2);
            Patient p3 = new Patient("12345678903","Jack Smith","1234567893");
            em.persist(p3);

            // When
            em.flush();
            em.clear();

            // Then
            long patientCount = underTest.count(em);
            assertThat(patientCount).isEqualTo(3L);
        }

    }












    @Nested
    @DisplayName("Count Search Input Tests")
    class CountSearchTests {

        @Test
        @DisplayName("Should count the search results for the 'fullName' field")
        void shouldReturnSearchCountForFullName() {

            // Given
            Patient p1 = new Patient("12345678901","John Doe","1234567890");
            em.persist(p1);
            Patient p2 = new Patient("12345678902","Mike Brown","1234567892");
            em.persist(p2);
            Patient p3 = new Patient("12345678903","John Wick","1234567893");
            em.persist(p3);


            // When
            em.flush();
            em.clear();
            long searchResultCount = underTest.countSearchResults("John","fullName",em);


            // Then
            assertThat(searchResultCount).isEqualTo(2L);

        }

        @Test
        @DisplayName("Should count the search results for the 'citizenNumber' field")
        void shouldReturnSearchCountForCitizenNumber() {

            // Given
            Patient p1 = new Patient("12345678901","John Doe","1234567890");
            em.persist(p1);
            Patient p2 = new Patient("12345678902","Mike Brown","1234567892");
            em.persist(p2);
            Patient p3 = new Patient("12345678903","John Wick","1234567893");
            em.persist(p3);

            // When
            em.flush();
            em.clear();
            long searchResultCount = underTest.countSearchResults("1234","citizenNumber",em);

            // Then
            assertThat(searchResultCount).isEqualTo(3L);

        }


        @Test
        @DisplayName("Should count when input contains the searched fullName value")
        void shouldCount_whenContainsFullName() {
            // Given
            Patient p1 = new Patient("12345678901","John Doe","1234567890");
            em.persist(p1);

            // When
            em.flush();
            em.clear();
            long searchResultCount = underTest.countSearchResults("Doe","fullName",em);

            // Then
            assertThat(searchResultCount).isEqualTo(1L);

        }



        @Test
        @DisplayName("Should return 0 when there is no such patient matched for the input")
        void shouldReturnZero_whenUnmatchedSearch() {

            // Given
            Patient p1 = new Patient("12345678901","John Doe","1234567890");
            em.persist(p1);

            // When
            em.flush();
            em.clear();
            long searchResultCountForCitizenNumber = underTest.countSearchResults("9876","citizenNumber",em);
            long searchResultCountForFullName = underTest.countSearchResults("Joe","fullName",em);

            // Then
            assertThat(searchResultCountForCitizenNumber).isEqualTo(0L);
            assertThat(searchResultCountForFullName).isEqualTo(0L);
        }


        @Test
        @DisplayName("Should throw a RuntimeException when field name is invalid")
        void shouldThrowException_whenInvalidSearchedFieldName() {

            assertThatExceptionOfType(RuntimeException.class)
                    .isThrownBy( ()-> underTest.countSearchResults("John","invalidFieldName",em))
                    .withMessage("Patient için geçersiz alan adı!");

        }


    }








    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {


        @Test
        @DisplayName("Should return List of paginated patients searched by fullName")
        void shouldReturnPaginatedPatientsForFullName() {

            // Given
            int totalPatients = 7;

            for (int i = 1; i <= totalPatients; i++) {
                Patient p = new Patient("1234567890" + i, "John Doe" + i, "123456789" + i);
                em.persist(p);
            }

            // When
            em.flush();
            em.clear();
            List<Patient> foundPatients = underTest.findByFieldPaginated(1, 10, "Joh", "fullName", em);


            // Then
            assertThat(foundPatients.size()).isEqualTo(totalPatients);

        }


        @Test
        @DisplayName("Should return list of patients that contains the search input within when searched by fullName")
        void shouldReturnResultsWithin_whenFullNameSearchContains() {

            // Given
            int totalPatients = 5;

            for (int i = 1; i <= totalPatients; i++) {
                Patient p = new Patient("1234567890" + i, "Jack Sparrow" + i, "123456789" + i);
                em.persist(p);
            }

            // When
            em.flush();
            em.clear();
            List<Patient> foundPatients = underTest.findByFieldPaginated(1, 3, "arrow", "fullName", em);


            // Then
            assertThat(foundPatients).hasSize(3);
            assertThat(foundPatients.get(0).getFullName()).isEqualTo("Jack Sparrow1");
            assertThat(foundPatients.get(1).getFullName()).isEqualTo("Jack Sparrow2");
            assertThat(foundPatients.get(2).getFullName()).isEqualTo("Jack Sparrow3");


        }


        @Test
        @DisplayName("Should return list of paginated patients searched by citizenNumber")
        void shouldReturnResult_whenSearchedByCitizenNumber() {


            // Given
            int totalPatients = 8;

            for (int i = 1; i <= totalPatients; i++) {
                Patient p = new Patient("1234567890" + i, "John Doe" + i, "123456789" + i);
                em.persist(p);
            }

            // When
            em.flush();
            em.clear();
            List<Patient> foundPatients = underTest.findByFieldPaginated(1,8,"123456789","citizenNumber",em);


            // Then
            assertThat(foundPatients.size()).isEqualTo(totalPatients);

        }


        @Test
        @DisplayName("Should throw RuntimeException when search field name is invalid")
        void shouldThrowException_whenInvalidSearchedFieldName() {
            assertThatExceptionOfType(RuntimeException.class)
                    .isThrownBy( ()-> underTest.findByFieldPaginated(1, 10, "John", "invalidField", em))
                    .withMessage("Patient için geçersiz alan adı!");
        }


        @Test
        @DisplayName("Should verify patients are lazily fetched")
        void shouldReturnLazyPatientsList() {

            // Given
            int totalPatients = 5;

            for (int i = 1; i <= totalPatients; i++) {
                Patient p = new Patient("1234567890" + i, "John Doe" + i, "123456789" + i);
                em.persist(p);
            }

            // When
            em.flush();
            em.clear();
            List<Patient> foundLazyPatients = underTest.findByFieldPaginated(1,5,"Joh","fullName",em);

            // Then
            for(Patient p : foundLazyPatients){
                PersistenceUnitUtil util = em.getEntityManagerFactory().getPersistenceUnitUtil();
                assertThat(util.isLoaded(p,"appointments")).isFalse();
            }



        }

        @Test
        @DisplayName("Should return empty list when page exceeds available data")
        void shouldReturnEmptyList_whenPageExceedsData() {

            // Given
            int totalPatients = 5;

            for (int i = 1; i <= totalPatients; i++) {
                Patient p = new Patient("1234567890" + i, "John Doe" + i, "123456789" + i);
                em.persist(p);
            }

            // When
            em.flush();
            em.clear();
            List<Patient> exceededPage = underTest.findByFieldPaginated(3,3,"1234","citizenNumber",em);

            // Then
            assertThat(exceededPage).isEmpty();


        }

        @Test
        @DisplayName("Should order results by ID")
        void shouldOrderResultsByID() {

            // Given

            Patient first = new Patient("12345678901", "Patient Q", "1234567891");
            em.persist(first);
            Patient second = new Patient("12345678902", "Patient X", "1234567892");
            em.persist(second);
            Patient third = new Patient("12345678903", "Patient Y", "1234567893");
            em.persist(third);
            Patient fourth = new Patient("12345678904", "Patient Z", "1234567894");
            em.persist(fourth);


            // When
            em.flush();
            List<Patient> foundPatients = underTest.findByFieldPaginated(1,8,"Patient","fullName",em);


            // Then
            assertThat(foundPatients).hasSize(4)
                    .extracting(Patient::getId)
                    .containsExactly(first.getId(),second.getId(),third.getId(),fourth.getId());



        }

        @Test
        @DisplayName("Should return correct page when using different page indices")
        void shouldReturnCorrectPage_whenUsingDifferentPageIndices() {

            // Given
            int totalPatients = 14;

            for (int i = 1; i <= totalPatients; i++) {
                String lastTwoDigits = i/10 < 1 ? "0"+i : String.valueOf(i);
                Patient p = new Patient("123456789" + lastTwoDigits, "John Doe" + i, "12345678" + lastTwoDigits);
                em.persist(p);
            }

            // When
            em.flush();
            em.clear();
            List<Patient> firstPage = underTest.findByFieldPaginated(1,4,"1234","citizenNumber",em);
            List<Patient> secondPage = underTest.findByFieldPaginated(2,4,"1234","citizenNumber",em);
            List<Patient> thirdPage = underTest.findByFieldPaginated(3,4,"1234","citizenNumber",em);
            List<Patient> fourthPage = underTest.findByFieldPaginated(4,4,"1234","citizenNumber",em);


            // Then
            assertThat(firstPage).hasSize(4);
            assertThat(secondPage).hasSize(4);
            assertThat(thirdPage).hasSize(4);
            assertThat(fourthPage).hasSize(2);

        }


    }







    @Nested
    @DisplayName("Find by Citizen Number Tests")
    class FindByCitizenNumberTests {

        @Test
        @DisplayName("Should lazily return Patient with citizenNumber")
        void shouldLazilyReturnPatient() {

            // Given
            Patient p1 = new Patient("12345678901","John Doe","1234567890");
            em.persist(p1);
            Patient p2 = new Patient("12345678902","Mike Brown","1234567892");
            em.persist(p2);
            Patient p3 = new Patient("12345678903","John Wick","1234567893");
            em.persist(p3);

            Appointment a1 = new Appointment("First consultation", LocalDate.now(),"Doctor X", "Brand X",false,LocalDate.now().plusDays(45),p2 );
            em.persist(a1);


            // When
            em.flush();
            em.clear();

            Patient foundLazyPatient = underTest.findByCitizenNumLazily(12345678902L,em);


            // Then
            PersistenceUnitUtil util = em.getEntityManagerFactory().getPersistenceUnitUtil();
            assertThat(util.isLoaded(foundLazyPatient, "appointments")).isFalse();

        }


        @Test
        @DisplayName("Should throw NoResultException when there is no citizenNumber with the input value")
        void shouldThrowException_whenNoMatchFound() {

            assertThatExceptionOfType(NoResultException.class)
                    .isThrownBy( ()-> underTest.findByCitizenNumLazily(12345678902L,em));

        }

    }








    @Nested
    @DisplayName("Integration Scenario Tests")
    class IntegrationScenarioTests {

        @Test
        @DisplayName("Save , update , delete , find and count the patient scenario")
        void shouldHandleCompleteCRUDScenario() {

            Patient patient = new Patient("12345678901","Fresh Patient","1234567890");
            underTest.save(patient,em);
            em.flush();
            em.clear();

            Patient reloadedPatient = underTest.findByCitizenNumLazily(12345678901L,em);
            assertThat(reloadedPatient).isNotNull();
            reloadedPatient.changePatientInfo("12345678999","Updated Patient","1234567891");
            em.flush();
            em.clear();

            Patient updatedPatient = underTest.findByCitizenNumLazily(12345678999L,em);
            assertThat(updatedPatient.getFullName()).isEqualTo("Updated Patient");
            assertThat(updatedPatient.getPhoneNumber()).isEqualTo(1234567891L);

            underTest.delete(updatedPatient,em);
            em.flush();
            em.clear();

            assertThatExceptionOfType(NoResultException.class)
                    .isThrownBy( ()-> underTest.findByCitizenNumLazily(12345678999L,em));

            assertThat(underTest.count(em)).isZero();

        }



        @Test
        @DisplayName("Complete patient pagination scenario")
        void shouldSimulatePaginationCorrectly() {

            int totalPatients = 11;
            int pageSize = 3;
            int pageCount = 4;

            for (int i = 1; i <= totalPatients; i++) {
                String lastTwoDigits = i/10 < 1 ? "0"+i : String.valueOf(i);
                Patient p = new Patient("123456789" + lastTwoDigits, "John Doe" + i, "12345678" + lastTwoDigits);
                em.persist(p);
            }

            em.flush();


            long searchResultCount = underTest.countSearchResults("John","fullName",em);
            assertThat(searchResultCount).isEqualTo(totalPatients);


            HashMap<Integer, List<Patient>> patientSearchResultPagination = new HashMap<>();
            List<Patient> patientResultPage;
            int index = 0;
            int foundPatientCount = 0;
            do {
                index++;
                patientResultPage = underTest.findByFieldPaginated(index,pageSize,"John","fullName",em);
                patientSearchResultPagination.put(index, patientResultPage);
                assertThat(!patientResultPage.isEmpty() && patientResultPage.size() <= pageSize).isTrue(); // verifying found List is in range of zero and pageSize
                foundPatientCount = foundPatientCount + patientResultPage.size();

            } while (index < pageCount);

            assertThat(patientSearchResultPagination.keySet().size()).isEqualTo(pageCount); // verifying number of pages retrieved correctly
            assertThat(index).isEqualTo(pageCount); // verifying number of do-while loop is equal to number of pages
            assertThat(foundPatientCount).isEqualTo(totalPatients); // verifying found number of patients is equal to totalPatients




        }


    }










}