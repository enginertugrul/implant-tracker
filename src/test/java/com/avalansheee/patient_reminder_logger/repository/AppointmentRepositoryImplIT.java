package com.avalansheee.patient_reminder_logger.repository;

import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.appointment.AppointmentRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.*;


class AppointmentRepositoryImplIT {

    private static EntityManagerFactory emf;
    private static AppointmentRepositoryImpl underTest;

    private Patient testPatient;
    private EntityManager em;
    private EntityTransaction tx;

    private final Long citizenNumberOfTestPatient = 12345678901L;

    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        underTest = new AppointmentRepositoryImpl();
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

        // Create test patient for each test
        testPatient = new Patient( citizenNumberOfTestPatient.toString(), "John Doe", "5551234567");
        em.persist(testPatient);
        em.flush(); // Ensure patient is persisted before creating appointments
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
    @DisplayName("Save Appointment Tests")
    class SaveAppointmentTests {

        @Test
        @DisplayName("Should establish bidirectional relationship with patient")
        void shouldEstablishBidirectionalRelationship() {
            // Given
            Appointment appointment = new Appointment(
                    "Test appointment",
                    LocalDate.now(),
                    "Dr. Jones",
                    "BrandY",
                    false,
                    LocalDate.now().plusDays(30),
                    testPatient
            );

            // When
            underTest.save(appointment, em);
            em.flush();
            em.clear();

            // Then
            Patient reloadedPatient = em.find(Patient.class, testPatient.getId());
            assertThat(reloadedPatient.getAppointments())
                    .hasSize(1)
                    .extracting(Appointment::getDescription)
                    .containsExactly("Test appointment");
        }

    }



        @Nested
        @DisplayName("Get By ID Tests")
        class GetByIdTests {


            @Test
            @DisplayName("Should load patient eagerly when getting by ID")
            void shouldLoadPatientEagerly_whenGettingById() {
                // Given
                Appointment appointment = createAndPersistAppointment(
                        "Test appointment",
                        LocalDate.now(),
                        "Dr. Smith",
                        "BrandX",
                        false,
                        LocalDate.now().plusDays(7)
                );
                em.clear();

                // When
                Appointment retrieved = underTest.getById(appointment.getId(), em);

                // Then - Patient should be accessible without lazy loading exception
                assertThat(retrieved.getPatient()).isNotNull();
                assertThat(retrieved.getPatient().getFullName()).isEqualTo("John Doe");
            }
        }


        @Nested
        @DisplayName("Update Appointment Tests")
        class UpdateAppointmentTests {

            @Test
            @DisplayName("Should preserve patient relationship after update")
            void shouldPreservePatientRelationshipAfterUpdate() {
                // Given
                Appointment appointment = createAndPersistAppointment(
                        "Original",
                        LocalDate.now(),
                        "Dr. Smith",
                        "BrandX",
                        false,
                        LocalDate.now().plusDays(7)
                );
                int originalPatientId = testPatient.getId();

                // When
                appointment.modifyAppointmentFields(
                        "Updated",
                        LocalDate.now(),
                        "Dr. Jones",
                        "BrandY",
                        true,
                        LocalDate.now()
                );
                underTest.update(appointment, em);
                em.flush();
                em.clear();

                // Then
                Appointment updated = underTest.getById(appointment.getId(), em);
                assertThat(updated.getPatient().getId()).isEqualTo(originalPatientId);
            }
        }


        @Nested
        @DisplayName("Delete Appointment Tests")
        class DeleteAppointmentTests {


            @Test
            @DisplayName("Should throw IllegalArgumentException when deleting non-existent appointment")
            void shouldThrowException_whenDeletingNonExistentAppointment() {
                // Given
                int nonExistentId = 99999;

                // When/Then
                assertThatThrownBy(() -> underTest.delete(nonExistentId, em))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Seçilen randevu bulunamadı.");
            }

            @Test
            @DisplayName("Should remove appointment from patient's collection")
            void shouldRemoveAppointmentFromPatientCollection() {
                // Given
                Appointment appointment = createAndPersistAppointment(
                        "To be deleted",
                        LocalDate.now(),
                        "Dr. Smith",
                        "BrandX",
                        false,
                        LocalDate.now().plusDays(7)
                );
                int appointmentId = appointment.getId();
                int patientId = testPatient.getId();

                // When
                underTest.delete(appointmentId, em);
                em.flush();
                em.clear();

                // Then
                Patient reloadedPatient = em.find(Patient.class, patientId);
                assertThat(reloadedPatient.getAppointments()).isEmpty();
            }

            @Test
            @DisplayName("Should delete only specified appointment when patient has multiple")
            void shouldDeleteOnlySpecifiedAppointment() {
                // Given
                Appointment first = createAndPersistAppointment(
                        "First",
                        LocalDate.now(),
                        "Dr. Smith",
                        "BrandX",
                        false,
                        LocalDate.now().plusDays(7)
                );
                Appointment second = createAndPersistAppointment(
                        "Second",
                        LocalDate.now(),
                        "Dr. Jones",
                        "BrandY",
                        false,
                        LocalDate.now().plusDays(14)
                );

                // When
                underTest.delete(first.getId(), em);
                em.flush();
                em.clear();

                // Then
                Appointment deletedFirst = underTest.getById(first.getId(), em);
                Appointment remainingSecond = underTest.getById(second.getId(), em);

                assertThat(deletedFirst).isNull();
                assertThat(remainingSecond).isNotNull();
                assertThat(remainingSecond.getDescription()).isEqualTo("Second");
            }
        }


        @Nested
        @DisplayName("Count By Status Tests")
        class CountByStatusTests {

            @Test
            @DisplayName("Should count appointments with status true")
            void shouldCountAppointmentsWithStatusTrue() {
                // Given
                createAndPersistAppointment("Completed 1", LocalDate.now(), "Dr. Smith", "BrandX", true, LocalDate.now().minusDays(1));
                createAndPersistAppointment("Completed 2", LocalDate.now(), "Dr. Jones", "BrandY", true, LocalDate.now().minusDays(2));
                createAndPersistAppointment("Pending", LocalDate.now(), "Dr. Brown", "BrandZ", false, LocalDate.now().plusDays(7));

                // When
                Long count = underTest.countByStatus(true, em);

                // Then
                assertThat(count).isEqualTo(2L);
            }

            @Test
            @DisplayName("Should count appointments with status false")
            void shouldCountAppointmentsWithStatusFalse() {
                // Given
                createAndPersistAppointment("Pending 1", LocalDate.now(), "Dr. Smith", "BrandX", false, LocalDate.now().plusDays(7));
                createAndPersistAppointment("Pending 2", LocalDate.now(), "Dr. Jones", "BrandY", false, LocalDate.now().plusDays(14));
                createAndPersistAppointment("Pending 3", LocalDate.now(), "Dr. Brown", "BrandZ", false, LocalDate.now().plusDays(21));
                createAndPersistAppointment("Completed", LocalDate.now(), "Dr. White", "BrandA", true, LocalDate.now().minusDays(1));

                // When
                Long count = underTest.countByStatus(false, em);

                // Then
                assertThat(count).isEqualTo(3L);
            }

            @Test
            @DisplayName("Should return zero when no appointments with given status")
            void shouldReturnZeroWhenNoAppointmentsWithStatus() {
                // Given
                createAndPersistAppointment("Pending", LocalDate.now(), "Dr. Smith", "BrandX", false, LocalDate.now().plusDays(7));

                // When
                Long count = underTest.countByStatus(true, em);

                // Then
                assertThat(count).isZero();
            }

            @Test
            @DisplayName("Should return zero when no appointments exist")
            void shouldReturnZeroWhenNoAppointmentsExist() {

                // When
                Long count = underTest.countByStatus(false, em);

                // Then
                assertThat(count).isZero();
            }
        }


        @Nested
        @DisplayName("Get Appointments For Record Date Tests")
        class GetAppointmentsForRecordDateTests {

            @Test
            @DisplayName("Should return appointments for specific record date with status false")
            void shouldReturnAppointmentsForRecordDate() {
                // Given
                LocalDate targetDate = LocalDate.of(2025, 3, 15);
                createAndPersistAppointment("On target date 1", targetDate, "Dr. Smith", "BrandX", false, targetDate.plusDays(30));
                createAndPersistAppointment("On target date 2", targetDate, "Dr. Jones", "BrandY", false, targetDate.plusDays(60));
                createAndPersistAppointment("Different date", targetDate.plusDays(1), "Dr. Brown", "BrandZ", false, targetDate.plusDays(90));

                // When
                List<Appointment> appointments = underTest.getAppointmentsForRecordDate(targetDate, em);

                // Then
                assertThat(appointments)
                        .hasSize(2)
                        .extracting(Appointment::getDescription)
                        .containsExactlyInAnyOrder("On target date 1", "On target date 2");
            }

            @Test
            @DisplayName("Should exclude completed appointments from record date query")
            void shouldExcludeCompletedAppointments() {
                // Given
                LocalDate targetDate = LocalDate.of(2025, 3, 15);
                createAndPersistAppointment("Pending", targetDate, "Dr. Smith", "BrandX", false, targetDate.plusDays(30));
                createAndPersistAppointment("Completed", targetDate, "Dr. Jones", "BrandY", true, targetDate.minusDays(1));

                // When
                List<Appointment> appointments = underTest.getAppointmentsForRecordDate(targetDate, em);

                // Then
                assertThat(appointments)
                        .hasSize(1)
                        .extracting(Appointment::getDescription)
                        .containsExactly("Pending");
            }

            @Test
            @DisplayName("Should eagerly fetch patient data")
            void shouldEagerlyFetchPatientData() {
                // Given
                LocalDate targetDate = LocalDate.of(2025, 3, 15);
                createAndPersistAppointment("Test", targetDate, "Dr. Smith", "BrandX", false, targetDate.plusDays(30));
                em.clear(); // Clear persistence context

                // When
                List<Appointment> appointments = underTest.getAppointmentsForRecordDate(targetDate, em);

                // Then - Should not throw lazy initialization exception
                assertThat(appointments).hasSize(1);
                assertThat(appointments.getFirst().getPatient().getFullName()).isEqualTo("John Doe");
            }

            @Test
            @DisplayName("Should return empty list when no appointments for date")
            void shouldReturnEmptyList_whenNoAppointmentsForDate() {
                // Given
                LocalDate dateWithNoAppointments = LocalDate.of(2026, 12, 25);

                // When
                List<Appointment> appointments = underTest.getAppointmentsForRecordDate(dateWithNoAppointments, em);

                // Then
                assertThat(appointments).isEmpty();
            }
        }


        @Nested
        @DisplayName("Get Registered Days Of Month Tests")
        class GetRegisteredDaysOfMonthTests {

            @Test
            @DisplayName("Should return distinct record dates within month range")
            void shouldReturnDistinctRecordDatesWithinMonthRange() {
                // Given
                YearMonth targetMonth = YearMonth.of(2025, 3);
                LocalDate firstDay = targetMonth.atDay(1);
                LocalDate lastDay = targetMonth.atEndOfMonth();

                createAndPersistAppointment("Day 5", firstDay.plusDays(4), "Dr. Smith", "BrandX", false, firstDay.plusDays(34));
                createAndPersistAppointment("Day 10-1", firstDay.plusDays(9), "Dr. Jones", "BrandY", false, firstDay.plusDays(39));
                createAndPersistAppointment("Day 10-2", firstDay.plusDays(9), "Dr. Brown", "BrandZ", false, firstDay.plusDays(39)); // Duplicate date
                createAndPersistAppointment("Day 20", firstDay.plusDays(19), "Dr. White", "BrandA", false, firstDay.plusDays(49));

                // When
                List<LocalDate> registeredDays = underTest.getRegisteredDaysOfTheMonth(firstDay, lastDay, em);

                // Then
                assertThat(registeredDays)
                        .hasSize(3)
                        .containsExactlyInAnyOrder(
                                firstDay.plusDays(4),
                                firstDay.plusDays(9),
                                firstDay.plusDays(19)
                        );
            }

            @Test
            @DisplayName("Should exclude dates outside month range")
            void shouldExcludeDatesOutsideMonthRange() {
                // Given
                YearMonth targetMonth = YearMonth.of(2025, 3);
                LocalDate firstDay = targetMonth.atDay(1);
                LocalDate lastDay = targetMonth.atEndOfMonth();

                createAndPersistAppointment("In March", firstDay.plusDays(10), "Dr. Smith", "BrandX", false, firstDay.plusDays(40));
                createAndPersistAppointment("In February", firstDay.minusDays(5), "Dr. Jones", "BrandY", false, firstDay.plusDays(25));
                createAndPersistAppointment("In April", lastDay.plusDays(5), "Dr. Brown", "BrandZ", false, lastDay.plusDays(35));

                // When
                List<LocalDate> registeredDays = underTest.getRegisteredDaysOfTheMonth(firstDay, lastDay, em);

                // Then
                assertThat(registeredDays)
                        .hasSize(1)
                        .containsExactly(firstDay.plusDays(10));
            }

            @Test
            @DisplayName("Should exclude completed appointments from registered days")
            void shouldExcludeCompletedAppointmentsFromRegisteredDays() {
                // Given
                YearMonth targetMonth = YearMonth.of(2025, 3);
                LocalDate firstDay = targetMonth.atDay(1);
                LocalDate lastDay = targetMonth.atEndOfMonth();

                createAndPersistAppointment("Pending", firstDay.plusDays(10), "Dr. Smith", "BrandX", false, firstDay.plusDays(40));
                createAndPersistAppointment("Completed", firstDay.plusDays(15), "Dr. Jones", "BrandY", true, firstDay.minusDays(1));

                // When
                List<LocalDate> registeredDays = underTest.getRegisteredDaysOfTheMonth(firstDay, lastDay, em);

                // Then
                assertThat(registeredDays)
                        .hasSize(1)
                        .containsExactly(firstDay.plusDays(10));
            }

            @Test
            @DisplayName("Should return empty list when no appointments in month")
            void shouldReturnEmptyListWhenNoAppointmentsInMonth() {
                // Given
                YearMonth emptyMonth = YearMonth.of(2026, 6);
                LocalDate firstDay = emptyMonth.atDay(1);
                LocalDate lastDay = emptyMonth.atEndOfMonth();

                // When
                List<LocalDate> registeredDays = underTest.getRegisteredDaysOfTheMonth(firstDay, lastDay, em);

                // Then
                assertThat(registeredDays).isEmpty();
            }
        }


        @Nested
        @DisplayName("Get Appointments For Patient Tests")
        class GetAppointmentsForPatientTests {

            @Test
            @DisplayName("Should return appointments for patient with status false")
            void shouldReturnPendingAppointmentsForPatient() {
                // Given
                createAndPersistAppointment("Pending 1", LocalDate.now(), "Dr. Smith", "BrandX", false, LocalDate.now().plusDays(7));
                createAndPersistAppointment("Pending 2", LocalDate.now(), "Dr. Jones", "BrandY", false, LocalDate.now().plusDays(14));
                createAndPersistAppointment("Completed", LocalDate.now(), "Dr. Brown", "BrandZ", true, LocalDate.now().minusDays(1));

                // When
                List<Appointment> appointments = underTest.getAppointmentsForPatient(citizenNumberOfTestPatient, false, em);

                // Then
                assertThat(appointments)
                        .hasSize(2)
                        .extracting(Appointment::getDescription)
                        .containsExactlyInAnyOrder("Pending 1", "Pending 2");
            }

            @Test
            @DisplayName("Should return appointments for patient with status true")
            void shouldReturnCompletedAppointmentsForPatient() {
                // Given
                createAndPersistAppointment("Completed 1", LocalDate.now(), "Dr. Smith", "BrandX", true, LocalDate.now().minusDays(30));
                createAndPersistAppointment("Completed 2", LocalDate.now(), "Dr. Jones", "BrandY", true, LocalDate.now().minusDays(20));
                createAndPersistAppointment("Pending", LocalDate.now(), "Dr. Brown", "BrandZ", false, LocalDate.now().plusDays(7));

                // When
                List<Appointment> appointments = underTest.getAppointmentsForPatient(citizenNumberOfTestPatient, true, em);

                // Then
                assertThat(appointments)
                        .hasSize(2)
                        .extracting(Appointment::getDescription)
                        .containsExactlyInAnyOrder("Completed 1", "Completed 2");
            }

            @Test
            @DisplayName("Should use EntityGraph to fetch patient data")
            void shouldUseEntityGraphToFetchPatientData() {
                // Given
                createAndPersistAppointment("Test", LocalDate.now(), "Dr. Smith", "BrandX", false, LocalDate.now().plusDays(7));
                em.clear();

                // When
                List<Appointment> appointments = underTest.getAppointmentsForPatient(citizenNumberOfTestPatient, false, em);

                // Then - Should not throw lazy initialization exception
                assertThat(appointments).hasSize(1);
                assertThat(appointments.getFirst().getPatient().getFullName()).isEqualTo("John Doe");
            }

            @Test
            @DisplayName("Should return empty list for non-existent citizen number")
            void shouldReturnEmptyListForNonExistentCitizenNumber() {
                // Given
                long nonExistentCitizenNumber = 99999999999L;
                createAndPersistAppointment("Test", LocalDate.now(), "Dr. Smith", "BrandX", false, LocalDate.now().plusDays(7));

                // When
                List<Appointment> appointments = underTest.getAppointmentsForPatient(nonExistentCitizenNumber, false, em);

                // Then
                assertThat(appointments).isEmpty();
            }

            @Test
            @DisplayName("Should return empty list when patient has no appointments with given status")
            void shouldReturnEmptyList_whenPatientHasNoAppointmentsWithStatus() {
                // Given
                createAndPersistAppointment("Pending only", LocalDate.now(), "Dr. Smith", "BrandX", false, LocalDate.now().plusDays(7));

                // When
                List<Appointment> completedAppointments = underTest.getAppointmentsForPatient(citizenNumberOfTestPatient, true, em);

                // Then
                assertThat(completedAppointments).isEmpty();
            }
        }


        @Nested
        @DisplayName("Get Notified Appointments Tests")
        class GetNotifiedAppointmentsTests {

            @Test
            @DisplayName("Should return paginated notified appointments")
            void shouldReturnPaginatedNotifiedAppointments() {
                // Given - Create 5 completed appointments
                for (int i = 1; i <= 5; i++) {
                    createAndPersistAppointment(
                            "Completed " + i,
                            LocalDate.now().minusDays(60 - i),
                            "Dr. Smith",
                            "BrandX",
                            true,
                            LocalDate.now().minusDays(30 - i)
                    );
                }
                em.flush();

                // When - Get first page (page 1, size 2)
                List<Appointment> firstPage = underTest.getNotifiedAppointments(1, 2, em);

                // Then
                assertThat(firstPage).hasSize(2);
            }

            @Test
            @DisplayName("Should return correct page when using different page indices")
            void shouldReturnCorrectPageForDifferentIndices() {
                // Given - Create 7 completed appointments
                for (int i = 1; i <= 7; i++) {
                    createAndPersistAppointment(
                            "Completed " + i,
                            LocalDate.now().minusDays(70 - i),
                            "Dr. Smith",
                            "BrandX",
                            true,
                            LocalDate.now().minusDays(35 - i)
                    );
                }
                em.flush();

                // When
                List<Appointment> page1 = underTest.getNotifiedAppointments(1, 3, em);
                List<Appointment> page2 = underTest.getNotifiedAppointments(2, 3, em);
                List<Appointment> page3 = underTest.getNotifiedAppointments(3, 3, em);

                // Then
                assertThat(page1).hasSize(3);
                assertThat(page2).hasSize(3);
                assertThat(page3).hasSize(1); // Last page with remaining item
            }

            @Test
            @DisplayName("Should only return completed appointments with status true")
            void shouldOnlyReturnCompletedAppointments() {
                // Given
                createAndPersistAppointment("Completed 1", LocalDate.now(), "Dr. Smith", "BrandX", true, LocalDate.now().minusDays(1));
                createAndPersistAppointment("Completed 2", LocalDate.now(), "Dr. Jones", "BrandY", true, LocalDate.now().minusDays(2));
                createAndPersistAppointment("Pending", LocalDate.now(), "Dr. Brown", "BrandZ", false, LocalDate.now().plusDays(7));
                em.flush();

                // When
                List<Appointment> notifiedAppointments = underTest.getNotifiedAppointments(1, 10, em);

                // Then
                assertThat(notifiedAppointments)
                        .hasSize(2)
                        .allMatch(a -> a.getStatus() == true);
            }

            @Test
            @DisplayName("Should eagerly fetch patient data")
            void shouldEagerlyFetchPatientData() {
                // Given
                createAndPersistAppointment("Completed", LocalDate.now(), "Dr. Smith", "BrandX", true, LocalDate.now().minusDays(1));
                em.flush();
                em.clear();

                // When
                List<Appointment> appointments = underTest.getNotifiedAppointments(1, 10, em);

                // Then - Should not throw lazy initialization exception
                assertThat(appointments).hasSize(1);
                assertThat(appointments.getFirst().getPatient().getFullName()).isEqualTo("John Doe");
            }

            @Test
            @DisplayName("Should return empty list when page exceeds available data")
            void shouldReturnEmptyList_whenPageExceedsData() {
                // Given
                createAndPersistAppointment("Completed", LocalDate.now(), "Dr. Smith", "BrandX", true, LocalDate.now().minusDays(1));
                em.flush();

                // When
                List<Appointment> emptyPage = underTest.getNotifiedAppointments(10, 10, em);

                // Then
                assertThat(emptyPage).isEmpty();
            }

            @Test
            @DisplayName("Should order results by ID")
            void shouldOrderResultsById() {
                // Given - Create appointments in specific order
                Appointment first = createAndPersistAppointment("First", LocalDate.now(), "Dr. Smith", "BrandX", true, LocalDate.now().minusDays(3));
                Appointment second = createAndPersistAppointment("Second", LocalDate.now(), "Dr. Jones", "BrandY", true, LocalDate.now().minusDays(2));
                Appointment third = createAndPersistAppointment("Third", LocalDate.now(), "Dr. Brown", "BrandZ", true, LocalDate.now().minusDays(1));
                em.flush();

                // When
                List<Appointment> appointments = underTest.getNotifiedAppointments(1, 10, em);

                // Then - Should be ordered by ID ascending
                assertThat(appointments)
                        .extracting(Appointment::getId)
                        .containsExactly(first.getId(), second.getId(), third.getId());
            }
        }


        @Nested
        @DisplayName("Appointment Reminder Tests")
        class AppointmentReminderTests {

            @Test
            @DisplayName("Should return appointments with scheduled date on or before target date")
            void shouldReturnAppointmentsOnOrBeforeTargetDate() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(7);
                createAndPersistAppointment("Before", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate.minusDays(2));
                createAndPersistAppointment("On target", LocalDate.now(), "Dr. Jones", "BrandY", false, targetDate);
                createAndPersistAppointment("After target", LocalDate.now(), "Dr. Brown", "BrandZ", false, targetDate.plusDays(2));
                em.flush();

                // When
                List<Appointment> appointments = underTest.getPendingAppointmentsUpTo(targetDate, em);

                // Then
                assertThat(appointments)
                        .hasSize(2)
                        .extracting(Appointment::getDescription)
                        .containsExactlyInAnyOrder("Before", "On target");
            }

            @Test
            @DisplayName("Should only return appointments with status false")
            void shouldOnlyReturnPendingAppointments() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(7);
                createAndPersistAppointment("Pending 1", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate.minusDays(1));
                createAndPersistAppointment("Pending 2", LocalDate.now(), "Dr. Jones", "BrandY", false, targetDate);
                createAndPersistAppointment("Completed", LocalDate.now().minusDays(10), "Dr. Brown", "BrandZ", true, LocalDate.now());
                em.flush();

                // When
                List<Appointment> appointments = underTest.getPendingAppointmentsUpTo(targetDate, em);

                // Then
                assertThat(appointments)
                        .hasSize(2)
                        .allMatch(a -> a.getStatus() == false);
            }

            @Test
            @DisplayName("Should order results by scheduled date ascending")
            void shouldOrderResultsByScheduledDateAscending() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(7);
                createAndPersistAppointment("Latest", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate);
                createAndPersistAppointment("Middle", LocalDate.now(), "Dr. Jones", "BrandY", false, targetDate.minusDays(2));
                createAndPersistAppointment("Earliest", LocalDate.now(), "Dr. Brown", "BrandZ", false, targetDate.minusDays(5));
                em.flush();

                // When
                List<Appointment> appointments = underTest.getPendingAppointmentsUpTo(targetDate, em);

                // Then
                assertThat(appointments)
                        .extracting(Appointment::getDescription)
                        .containsExactly("Earliest", "Middle", "Latest");
            }

            @Test
            @DisplayName("Should eagerly fetch patient data using inner join")
            void shouldEagerlyFetchPatientDataUsingInnerJoin() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(7);
                createAndPersistAppointment("Test", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate);
                em.flush();
                em.clear();

                // When
                List<Appointment> appointments = underTest.getPendingAppointmentsUpTo(targetDate, em);

                // Then - Should not throw lazy initialization exception
                assertThat(appointments).hasSize(1);
                assertThat(appointments.getFirst().getPatient().getFullName()).isEqualTo("John Doe");
            }

            @Test
            @DisplayName("Should return empty list when no appointments meet criteria")
            void shouldReturnEmptyList_whenNoAppointmentsMeetCriteria() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(7);
                createAndPersistAppointment("Future", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate.plusDays(30));
                em.flush();

                // When
                List<Appointment> appointments = underTest.getPendingAppointmentsUpTo(targetDate, em);

                // Then
                assertThat(appointments).isEmpty();
            }

            @Test
            @DisplayName("Should include appointments scheduled for today")
            void shouldIncludeAppointmentsScheduledForToday() {
                // Given
                LocalDate today = LocalDate.now();
                createAndPersistAppointment("Today's appointment", today.minusDays(30), "Dr. Smith", "BrandX", false, today);
                em.flush();

                // When
                List<Appointment> appointments = underTest.getPendingAppointmentsUpTo(today, em);

                // Then
                assertThat(appointments)
                        .hasSize(1)
                        .extracting(Appointment::getDescription)
                        .containsExactly("Today's appointment");
            }
        }


        @Nested
        @DisplayName("Get Overlap Count Tests")
        class GetOverlapCountTests {

            @Test
            @DisplayName("Should count overlapping appointments for same doctor and date")
            void shouldCountOverlappingAppointments() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(30);
                String doctorName = "Dr. Smith";

                createAndPersistAppointment("Overlap 1", LocalDate.now().minusDays(60), doctorName, "BrandX", false, targetDate);
                createAndPersistAppointment("Overlap 2", LocalDate.now().minusDays(50), doctorName, "BrandY", false, targetDate);
                createAndPersistAppointment("Overlap 3", LocalDate.now().minusDays(40), doctorName, "BrandZ", false, targetDate);
                em.flush();

                // When
                Long overlapCount = underTest.getOverlapCount(targetDate, doctorName, em);

                // Then
                assertThat(overlapCount).isEqualTo(3L);
            }

            @Test
            @DisplayName("Should not count appointments with different doctor")
            void shouldNotCountAppointmentsWithDifferentDoctor() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(30);
                createAndPersistAppointment("Dr. Smith", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate);
                createAndPersistAppointment("Dr. Jones", LocalDate.now(), "Dr. Jones", "BrandY", false, targetDate);
                em.flush();

                // When
                Long overlapCount = underTest.getOverlapCount(targetDate, "Dr. Smith", em);

                // Then
                assertThat(overlapCount).isEqualTo(1L);
            }

            @Test
            @DisplayName("Should not count appointments with different scheduled date")
            void shouldNotCountAppointmentsWithDifferentScheduledDate() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(30);
                String doctorName = "Dr. Smith";
                createAndPersistAppointment("Target date", LocalDate.now(), doctorName, "BrandX", false, targetDate);
                createAndPersistAppointment("Different date", LocalDate.now(), doctorName, "BrandY", false, targetDate.plusDays(1));
                em.flush();

                // When
                Long overlapCount = underTest.getOverlapCount(targetDate, doctorName, em);

                // Then
                assertThat(overlapCount).isEqualTo(1L);
            }

            @Test
            @DisplayName("Should not count completed appointments")
            void shouldNotCountCompletedAppointments() {
                // Given
                LocalDate targetDate = LocalDate.now();
                String doctorName = "Dr. Smith";
                createAndPersistAppointment("Pending", targetDate.minusDays(30), doctorName, "BrandX", false, targetDate);
                createAndPersistAppointment("Completed", targetDate.minusDays(30), doctorName, "BrandY", true, targetDate);
                em.flush();

                // When
                Long overlapCount = underTest.getOverlapCount(targetDate, doctorName, em);

                // Then
                assertThat(overlapCount).isEqualTo(1L);
            }

            @Test
            @DisplayName("Should return zero when no overlapping appointments")
            void shouldReturnZero_whenNoOverlappingAppointments() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(30);
                String doctorName = "Dr. NonExistent";

                // When
                Long overlapCount = underTest.getOverlapCount(targetDate, doctorName, em);

                // Then
                assertThat(overlapCount).isZero();
            }

            @Test
            @DisplayName("Should handle case-sensitive doctor name matching")
            void shouldHandleCaseSensitiveDoctorNameMatching() {
                // Given
                LocalDate targetDate = LocalDate.now().plusDays(30);
                createAndPersistAppointment("Test", LocalDate.now(), "Dr. Smith", "BrandX", false, targetDate);
                em.flush();

                // When
                Long exactMatch = underTest.getOverlapCount(targetDate, "Dr. Smith", em);
                Long differentCase = underTest.getOverlapCount(targetDate, "dr. smith", em);

                // Then
                assertThat(exactMatch).isEqualTo(1L);
                assertThat(differentCase).isZero(); // Case sensitive
            }
        }


        @Nested
        @DisplayName("Integration Scenario Tests")
        class IntegrationScenarioTests {

            @Test
            @DisplayName("Complete CRUD workflow for single appointment")
            void shouldHandleCompleteCRUDWorkflow() {
                // Create
                Appointment appointment = createAndPersistAppointment(
                        "Test appointment",
                        LocalDate.now().minusDays(30),
                        "Dr. Smith",
                        "BrandX",
                        false,
                        LocalDate.now().plusDays(7)
                );
                int appointmentId = appointment.getId();
                em.flush();
                em.clear();

                // Read
                Appointment retrieved = underTest.getById(appointmentId, em);
                assertThat(retrieved).isNotNull();
                assertThat(retrieved.getDescription()).isEqualTo("Test appointment");

                // Update
                retrieved.modifyAppointmentFields(
                        "Updated appointment",
                        LocalDate.now().minusDays(25),
                        "Dr. Jones",
                        "BrandY",
                        true,
                        LocalDate.now()
                );
                underTest.update(retrieved, em);
                em.flush();
                em.clear();

                Appointment updated = underTest.getById(appointmentId, em);
                assertThat(updated.getDescription()).isEqualTo("Updated appointment");
                assertThat(updated.getDoctorName()).isEqualTo("Dr. Jones");

                // Delete
                underTest.delete(appointmentId, em);
                em.flush();
                em.clear();

                Appointment deleted = underTest.getById(appointmentId, em);
                assertThat(deleted).isNull();
            }

            @Test
            @DisplayName("Multiple patients with independent appointments")
            void shouldHandleMultiplePatientsIndependently() {
                // Given - Create second patient
                Patient secondPatient = new Patient("98765432109", "Jane Smith", "5559876543");
                em.persist(secondPatient);
                em.flush();

                // Create appointments for both patients
                Appointment johnAppointment = new Appointment(
                        "John's appointment",
                        LocalDate.now(),
                        "Dr. Smith",
                        "BrandX",
                        false,
                        LocalDate.now().plusDays(7),
                        testPatient
                );
                Appointment janeAppointment = new Appointment(
                        "Jane's appointment",
                        LocalDate.now(),
                        "Dr. Jones",
                        "BrandY",
                        false,
                        LocalDate.now().plusDays(14),
                        secondPatient
                );

                underTest.save(johnAppointment, em);
                underTest.save(janeAppointment, em);
                em.flush();

                // When
                List<Appointment> johnAppointments = underTest.getAppointmentsForPatient(12345678901L, false, em);
                List<Appointment> janeAppointments = underTest.getAppointmentsForPatient(98765432109L, false, em);

                // Then
                assertThat(johnAppointments).hasSize(1);
                assertThat(johnAppointments.getFirst().getPatient().getFullName()).isEqualTo("John Doe");

                assertThat(janeAppointments).hasSize(1);
                assertThat(janeAppointments.getFirst().getPatient().getFullName()).isEqualTo("Jane Smith");
            }

            @Test
            @DisplayName("Complex query scenario with multiple filters")
            void shouldHandleComplexQueryScenario() {
                // Given - Create diverse set of appointments
                LocalDate recordDate = LocalDate.now().minusDays(30);
                LocalDate targetScheduledDate = LocalDate.now().plusDays(30);

                // Same record date, pending
                createAndPersistAppointment("Pending on record date", recordDate, "Dr. Smith", "BrandX", false, targetScheduledDate);

                // Same record date, completed
                createAndPersistAppointment("Completed on record date", recordDate, "Dr. Jones", "BrandY", true, LocalDate.now().minusDays(1));

                // Different record date, pending, same scheduled date
                createAndPersistAppointment("Different record date", recordDate.plusDays(5), "Dr. Smith", "BrandZ", false, targetScheduledDate);

                em.flush();

                // When - Query by record date (should get only pending)
                List<Appointment> byRecordDate = underTest.getAppointmentsForRecordDate(recordDate, em);

                // Query overlap count (should count both Dr. Smith appointments)
                Long overlapCount = underTest.getOverlapCount(targetScheduledDate, "Dr. Smith", em);

                // Query completed appointments
                Long completedCount = underTest.countByStatus(true, em);

                // Then
                assertThat(byRecordDate).hasSize(1);
                assertThat(byRecordDate.getFirst().getDescription()).isEqualTo("Pending on record date");
                assertThat(overlapCount).isEqualTo(2L);
                assertThat(completedCount).isEqualTo(1L);
            }

            @Test
            @DisplayName("Reminder summary categorization scenario")
            void shouldCategorizeReminderSummaryCorrectly() {
                // Given
                LocalDate today = LocalDate.now();
                LocalDate checkDate = today.plusDays(7);

                // Overdue (alarmed)
                createAndPersistAppointment("Overdue", LocalDate.now().minusDays(60), "Dr. Smith", "BrandX", false, today.minusDays(5));

                // Due today (alarmed)
                createAndPersistAppointment("Due today", LocalDate.now().minusDays(30), "Dr. Jones", "BrandY", false, today);

                // Upcoming within check range
                createAndPersistAppointment("Upcoming 1", LocalDate.now().minusDays(25), "Dr. Brown", "BrandZ", false, checkDate);
                createAndPersistAppointment("Upcoming 2", LocalDate.now().minusDays(20), "Dr. White", "BrandA", false, checkDate.minusDays(2));

                // Beyond check range
                createAndPersistAppointment("Future", LocalDate.now().minusDays(15), "Dr. Black", "BrandB", false, checkDate.plusDays(10));

                em.flush();

                // When
                List<Appointment> pendingAppointments = underTest.getPendingAppointmentsUpTo(checkDate, em);

                // Then
                assertThat(pendingAppointments).hasSize(4);

                // Verify ordering by scheduled date
                assertThat(pendingAppointments)
                        .isSortedAccordingTo(Comparator.comparing(Appointment::getScheduledDate));

                // Verify alarmed appointments (scheduled <= today)
                long alarmedCount = pendingAppointments.stream()
                        .filter(a -> !a.getScheduledDate().isAfter(today))
                        .count();
                assertThat(alarmedCount).isEqualTo(2L);

                // Verify upcoming appointments (scheduled > today && <= checkDate)
                long upcomingCount = pendingAppointments.stream()
                        .filter(a -> a.getScheduledDate().isAfter(today) && !a.getScheduledDate().isAfter(checkDate))
                        .count();
                assertThat(upcomingCount).isEqualTo(2L);
            }

            @Test
            @DisplayName("Monthly calendar view scenario")
            void shouldSupportMonthlyCalendarView() {
                // Given - March 2025
                YearMonth targetMonth = YearMonth.of(2025, 3);
                LocalDate firstDay = targetMonth.atDay(1);
                LocalDate lastDay = targetMonth.atEndOfMonth();

                // Create appointments on various days
                createAndPersistAppointment("Day 5", firstDay.plusDays(4), "Dr. Smith", "BrandX", false, firstDay.plusDays(34));
                createAndPersistAppointment("Day 5 again", firstDay.plusDays(4), "Dr. Jones", "BrandY", false, firstDay.plusDays(35));
                createAndPersistAppointment("Day 15", firstDay.plusDays(14), "Dr. Brown", "BrandZ", false, firstDay.plusDays(44));
                createAndPersistAppointment("Day 25", firstDay.plusDays(24), "Dr. White", "BrandA", false, firstDay.plusDays(54));

                em.flush();

                // When - Get registered days
                List<LocalDate> registeredDays = underTest.getRegisteredDaysOfTheMonth(firstDay, lastDay, em);

                // Then - Should have 3 unique days
                assertThat(registeredDays).hasSize(3);

                // For each registered day, should be able to query appointments
                LocalDate day5 = firstDay.plusDays(4);
                List<Appointment> appointmentsOnDay5 = underTest.getAppointmentsForRecordDate(day5, em);
                assertThat(appointmentsOnDay5).hasSize(2);
            }
        }




        // Creates and persists an Appointment entity, returns it
        private Appointment createAndPersistAppointment(
                String description,
                LocalDate recordDate,
                String doctorName,
                String implantBrand,
                boolean status,
                LocalDate scheduledDate) {

            Appointment appointment = new Appointment(
                    description,
                    recordDate,
                    doctorName,
                    implantBrand,
                    status,
                    scheduledDate,
                    testPatient
            );
            underTest.save(appointment, em);
            return appointment;
        }




}