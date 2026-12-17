package com.enginertugrul.implant_tracker.service.integration;

import com.enginertugrul.implant_tracker.model.dto.appointment.*;
import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.entity.Patient;
import com.enginertugrul.implant_tracker.repository.appointment.AppointmentRepositoryImpl;
import com.enginertugrul.implant_tracker.service.appointment.AppointmentServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.*;


class AppointmentServiceImplIT {

    private static EntityManagerFactory emf;
    private static AppointmentServiceImpl underTest;
    private static AppointmentRepositoryImpl appointmentRepository;

    private int testPatientId;

    @BeforeAll
    static void setUpBeforeClass() {
        emf = Persistence.createEntityManagerFactory("test");
        TransactionRunner txRunner = new TransactionRunner(emf);
        appointmentRepository = new AppointmentRepositoryImpl();
        underTest = new AppointmentServiceImpl(txRunner, appointmentRepository);
    }

    @AfterAll
    static void tearDownAfterClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        testPatientId = createTestPatient("12345678901", "John Doe", "5551234567");
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }


    @Nested
    @DisplayName("Create Appointment Tests")
    class CreateAppointmentTests {

        @Test
        @DisplayName("Should successfully create an appointment with valid data")
        void shouldCreateAppointmentSuccessfully() {
            // Given
            LocalDate recordDate = LocalDate.now().minusDays(30);
            LocalDate scheduledDate = LocalDate.now().plusDays(7);
            AppointmentFormDTO formDTO = createAppointmentForm(
                    recordDate,
                    "Initial consultation",
                    "Dr. Smith",
                    "BrandX",
                    scheduledDate,
                    false
            );

            // When
            underTest.createAppointment(formDTO, testPatientId);

            // Then
            Long count = underTest.getNumberOfAppointmentsByStatus(false);
            assertThat(count).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should create multiple appointments for same patient")
        void shouldCreateMultipleAppointmentsForSamePatient() {
            // Given
            LocalDate baseDate = LocalDate.now();
            AppointmentFormDTO firstAppointment = createAppointmentForm(
                    baseDate.minusDays(60),
                    "First visit",
                    "Dr. Smith",
                    "BrandX",
                    baseDate.plusDays(30),
                    false
            );
            AppointmentFormDTO secondAppointment = createAppointmentForm(
                    baseDate.minusDays(30),
                    "Follow-up",
                    "Dr. Jones",
                    "BrandY",
                    baseDate.plusDays(60),
                    false
            );

            // When
            underTest.createAppointment(firstAppointment, testPatientId);
            underTest.createAppointment(secondAppointment, testPatientId);

            // Then
            List<AppointmentViewDTO> appointments = underTest.getAppointmentsForPatient(
                    12345678901L,
                    false
            );
            assertThat(appointments)
                    .hasSize(2)
                    .extracting(AppointmentViewDTO::getDescription)
                    .containsExactlyInAnyOrder("First visit", "Follow-up");
        }

        @Test
        @DisplayName("Should throw ServiceException when database error occurs during creation")
        void shouldThrowServiceExceptionOnDatabaseError() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();
            AppointmentFormDTO formDTO = createAppointmentForm(
                    LocalDate.now(),
                    "Test",
                    "Dr. Test",
                    "Brand",
                    LocalDate.now().plusDays(1),
                    false
            );

            // When/Then
            assertThatThrownBy(() -> brokenService.createAppointment(formDTO, testPatientId))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu oluşturulurken");
        }


    }


    @Nested
    @DisplayName("Update Appointment Tests")
    class UpdateAppointmentTests {

        @Test
        @DisplayName("Should successfully update appointment fields")
        void shouldUpdateAppointmentFieldsSuccessfully() {
            // Given
            int appointmentId = createTestAppointment(
                    LocalDate.now().minusDays(30),
                    "Original description",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().plusDays(7),
                    false
            );

            AppointmentFormDTO updatedForm = createAppointmentForm(
                    LocalDate.now().minusDays(25),
                    "Updated description",
                    "Dr. Jones",
                    "BrandY",
                    LocalDate.now().plusDays(14),
                    false
            );

            // When
            underTest.updateAppointment(updatedForm, appointmentId);

            // Then
            AppointmentViewDTO updated = underTest.getAppointmentDetails(appointmentId);
            assertThat(updated)
                    .extracting(
                            AppointmentViewDTO::getDescription,
                            AppointmentViewDTO::getDoctorName,
                            AppointmentViewDTO::getImplantBrand,
                            AppointmentViewDTO::getStatus
                    )
                    .containsExactly(
                            "Updated description",
                            "Dr. Jones",
                            "BrandY",
                            false
                    );
            assertThat(updated.getScheduledDate()).isEqualTo(LocalDate.now().plusDays(14));
        }

        @Test
        @DisplayName("Should update appointment status from false to true")
        void shouldUpdateAppointmentStatusToCompleted() {
            // Given
            int appointmentId = createTestAppointment(
                    LocalDate.now().minusDays(10),
                    "Consultation",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().minusDays(1),
                    false
            );

            AppointmentFormDTO completedForm = createAppointmentForm(
                    LocalDate.now().minusDays(10),
                    "Consultation",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().minusDays(1),
                    true
            );

            // When
            underTest.updateAppointment(completedForm, appointmentId);

            // Then
            Long alarmedCount = underTest.getNumberOfAppointmentsByStatus(false);
            Long completedCount = underTest.getNumberOfAppointmentsByStatus(true);
            assertThat(alarmedCount).isZero();
            assertThat(completedCount).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should throw ServiceException when updating non-existent appointment")
        void shouldThrowServiceExceptionWhenUpdatingNonExistentAppointment() {
            // Given
            int nonExistentId = 99999;
            AppointmentFormDTO formDTO = createAppointmentForm(
                    LocalDate.now(),
                    "Test",
                    "Dr. Test",
                    "Brand",
                    LocalDate.now().plusDays(1),
                    false
            );

            assertThatThrownBy(() -> underTest.updateAppointment(formDTO, nonExistentId))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu güncellenirken");
        }
    }



    @Nested
    @DisplayName("Delete Appointment Tests")
    class DeleteAppointmentTests {

        @Test
        @DisplayName("Should successfully delete an existing appointment")
        void shouldDeleteAppointmentSuccessfully() {
            // Given
            int appointmentId = createTestAppointment(
                    LocalDate.now().minusDays(30),
                    "To be deleted",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().plusDays(7),
                    false
            );

            // When
            underTest.deleteAppointment(appointmentId);

            // Then
            Long count = underTest.getNumberOfAppointmentsByStatus(false);
            assertThat(count).isZero();
        }

        @Test
        @DisplayName("Should delete appointment and reduce count correctly")
        void shouldReduceCountAfterDeletion() {
            // Given
            createTestAppointment(
                    LocalDate.now().minusDays(30),
                    "First appointment",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().plusDays(7),
                    false
            );
            int secondAppointmentId = createTestAppointment(
                    LocalDate.now().minusDays(20),
                    "Second appointment",
                    "Dr. Jones",
                    "BrandY",
                    LocalDate.now().plusDays(14),
                    false
            );

            // When
            underTest.deleteAppointment(secondAppointmentId);

            // Then
            Long remainingCount = underTest.getNumberOfAppointmentsByStatus(false);
            assertThat(remainingCount).isEqualTo(1L);
        }



        @Test
        @DisplayName("Should throw IllegalArgumentException when deleting non-existent appointment")
        void shouldThrowException_whenDeletingNonExistentAppointment() {
            // Given
            int nonExistentId = 99999;

            // When/Then
            assertThatThrownBy(() -> underTest.deleteAppointment(nonExistentId))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu silinirken");
        }


        @Test
        @DisplayName("Should throw ServiceException when deleting with closed EMF")
        void shouldThrowServiceExceptionOnDatabaseError() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.deleteAppointment(1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu silinirken");
        }
    }


    @Nested
    @DisplayName("Query Appointment Tests")
    class QueryAppointmentTests {

        @Test
        @DisplayName("Should return appointments for specific record date")
        void shouldReturnAppointmentsForChosenRecordDate() {
            // Given
            LocalDate targetRecordDate = LocalDate.of(2025, 1, 15);
            createTestAppointment(
                    targetRecordDate,
                    "First on target date",
                    "Dr. Smith",
                    "BrandX",
                    targetRecordDate.plusDays(30),
                    false
            );
            createTestAppointment(
                    targetRecordDate,
                    "Second on target date",
                    "Dr. Jones",
                    "BrandY",
                    targetRecordDate.plusDays(60),
                    false
            );
            createTestAppointment(
                    targetRecordDate.plusDays(1),
                    "Different date",
                    "Dr. Brown",
                    "BrandZ",
                    targetRecordDate.plusDays(90),
                    false
            );

            // When
            List<AppointmentViewDTO> appointments = underTest
                    .getAppointmentsForChosenRecordDate(targetRecordDate);

            // Then
            assertThat(appointments)
                    .hasSize(2)
                    .extracting(AppointmentViewDTO::getDescription)
                    .containsExactlyInAnyOrder("First on target date", "Second on target date");
        }

        @Test
        @DisplayName("Should return empty list when no appointments for record date")
        void shouldReturnEmptyListWhenNoAppointmentsForDate() {
            // Given
            LocalDate dateWithNoAppointments = LocalDate.of(2025, 12, 25);

            // When
            List<AppointmentViewDTO> appointments = underTest
                    .getAppointmentsForChosenRecordDate(dateWithNoAppointments);

            // Then
            assertThat(appointments).isEmpty();
        }

        @Test
        @DisplayName("Should return appointments for patient filtered by status")
        void shouldReturnAppointmentsForPatientByStatus() {
            // Given
            long citizenNumber = 12345678901L;
            createTestAppointment(
                    LocalDate.now().minusDays(60),
                    "Completed appointment",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().minusDays(30),
                    true
            );
            createTestAppointment(
                    LocalDate.now().minusDays(30),
                    "Pending appointment",
                    "Dr. Jones",
                    "BrandY",
                    LocalDate.now().plusDays(30),
                    false
            );

            // When
            List<AppointmentViewDTO> completedAppointments = underTest
                    .getAppointmentsForPatient(citizenNumber, true);
            List<AppointmentViewDTO> pendingAppointments = underTest
                    .getAppointmentsForPatient(citizenNumber, false);

            // Then
            assertThat(completedAppointments).hasSize(1);
            assertThat(completedAppointments.getFirst().getDescription()).isEqualTo("Completed appointment");
            assertThat(pendingAppointments).hasSize(1);
            assertThat(pendingAppointments.getFirst().getDescription()).isEqualTo("Pending appointment");
        }

        @Test
        @DisplayName("Should return appointment details by ID")
        void shouldReturnAppointmentDetailsById() {
            // Given
            LocalDate recordDate = LocalDate.now().minusDays(30);
            LocalDate scheduledDate = LocalDate.now().plusDays(7);
            int appointmentId = createTestAppointment(
                    recordDate,
                    "Detailed appointment",
                    "Dr. Smith",
                    "BrandX",
                    scheduledDate,
                    false
            );

            // When
            AppointmentViewDTO details = underTest.getAppointmentDetails(appointmentId);

            // Then
            assertThat(details).isNotNull();
            assertThat(details.getId()).isEqualTo(appointmentId);
            assertThat(details.getDescription()).isEqualTo("Detailed appointment");
            assertThat(details.getDoctorName()).isEqualTo("Dr. Smith");
            assertThat(details.getImplantBrand()).isEqualTo("BrandX");
            assertThat(details.getRecordDate()).isEqualTo(recordDate);
            assertThat(details.getScheduledDate()).isEqualTo(scheduledDate);
            assertThat(details.getStatus()).isFalse();
            assertThat(details.getFullName()).isEqualTo("John Doe");
            assertThat(details.getPhoneNumber()).isEqualTo(5551234567L);
            assertThat(details.getCitizenNumber()).isEqualTo(12345678901L);
        }
    }


    @Nested
    @DisplayName("Count and Statistics Tests")
    class CountAndStatisticsTests {

        @Test
        @DisplayName("Should return correct count of appointments by status")
        void shouldReturnCorrectCountByStatus() {
            // Given
            createTestAppointment(
                    LocalDate.now().minusDays(60),
                    "Completed 1",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().minusDays(30),
                    true
            );
            createTestAppointment(
                    LocalDate.now().minusDays(50),
                    "Completed 2",
                    "Dr. Jones",
                    "BrandY",
                    LocalDate.now().minusDays(20),
                    true
            );
            createTestAppointment(
                    LocalDate.now().minusDays(30),
                    "Pending 1",
                    "Dr. Brown",
                    "BrandZ",
                    LocalDate.now().plusDays(30),
                    false
            );

            // When
            Long completedCount = underTest.getNumberOfAppointmentsByStatus(true);
            Long pendingCount = underTest.getNumberOfAppointmentsByStatus(false);

            // Then
            assertThat(completedCount).isEqualTo(2L);
            assertThat(pendingCount).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should return zero when no appointments with given status exist")
        void shouldReturnZeroWhenNoAppointmentsWithStatus() {
            // Given - no appointments created

            // When
            Long count = underTest.getNumberOfAppointmentsByStatus(true);

            // Then
            assertThat(count).isZero();
        }

        @Test
        @DisplayName("Should return overlap count for same doctor and scheduled date")
        void shouldReturnOverlapCountForDoctorAndDate() {
            // Given
            LocalDate targetDate = LocalDate.now().plusDays(30);
            String doctorName = "Dr. Smith";

            createTestAppointment(
                    LocalDate.now().minusDays(60),
                    "First overlap",
                    doctorName,
                    "BrandX",
                    targetDate,
                    false
            );
            createTestAppointment(
                    LocalDate.now().minusDays(50),
                    "Second overlap",
                    doctorName,
                    "BrandY",
                    targetDate,
                    false
            );
            createTestAppointment(
                    LocalDate.now().minusDays(40),
                    "Third overlap",
                    doctorName,
                    "BrandZ",
                    targetDate,
                    false
            );
            createTestAppointment(
                    LocalDate.now().minusDays(30),
                    "Different doctor",
                    "Dr. Jones",
                    "BrandA",
                    targetDate,
                    false
            );

            // When
            int overlapCount = underTest.getOverlapCountOnScheduledDate(targetDate, doctorName);

            // Then
            assertThat(overlapCount).isEqualTo(3);
        }

        @Test
        @DisplayName("Should return zero overlap when no appointments for doctor and date")
        void shouldReturnZeroOverlapWhenNoAppointments() {
            // Given
            LocalDate futureDate = LocalDate.now().plusDays(100);
            String doctorName = "Dr. Nonexistent";

            // When
            int overlapCount = underTest.getOverlapCountOnScheduledDate(futureDate, doctorName);

            // Then
            assertThat(overlapCount).isZero();
        }

        @Test
        @DisplayName("Should return registered days of month")
        void shouldReturnRegisteredDaysOfMonth() {
            // Given
            YearMonth targetMonth = YearMonth.of(2025, 3);
            LocalDate firstDay = targetMonth.atDay(1);

            createTestAppointment(
                    firstDay.plusDays(4),  // Day 5
                    "Appointment 1",
                    "Dr. Smith",
                    "BrandX",
                    firstDay.plusDays(34),
                    false
            );
            createTestAppointment(
                    firstDay.plusDays(9),  // Day 10
                    "Appointment 2",
                    "Dr. Jones",
                    "BrandY",
                    firstDay.plusDays(39),
                    false
            );
            createTestAppointment(
                    firstDay.plusDays(14), // Day 15
                    "Appointment 3",
                    "Dr. Brown",
                    "BrandZ",
                    firstDay.plusDays(44),
                    false
            );
            createTestAppointment(
                    firstDay.plusDays(9),  // Day 10 again (duplicate)
                    "Appointment 4",
                    "Dr. White",
                    "BrandA",
                    firstDay.plusDays(39),
                    false
            );

            // When
            HashSet<Integer> registeredDays = underTest
                    .getRegisteredDaysOfTheMonthAsInteger(targetMonth);

            // Then
            assertThat(registeredDays)
                    .hasSize(3)
                    .containsExactlyInAnyOrder(5, 10, 15);
        }

        @Test
        @DisplayName("Should return empty set when no appointments in month")
        void shouldReturnEmptySetWhenNoAppointmentsInMonth() {
            // Given
            YearMonth emptyMonth = YearMonth.of(2026, 6);

            // When
            HashSet<Integer> registeredDays = underTest
                    .getRegisteredDaysOfTheMonthAsInteger(emptyMonth);

            // Then
            assertThat(registeredDays).isEmpty();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when YearMonth is null")
        void shouldThrowExceptionWhenYearMonthIsNull() {
            assertThatThrownBy(() -> underTest.getRegisteredDaysOfTheMonthAsInteger(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Tarih bilgisi boş olamaz.");
        }
    }



    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {

        @Test
        @DisplayName("Should return notified appointments with pagination")
        void shouldReturnNotifiedAppointmentsWithPagination() {
            // Given - Create 5 completed (notified) appointments
            for (int i = 1; i <= 5; i++) {
                createTestAppointment(
                        LocalDate.now().minusDays(60 + i),
                        "Notified " + i,
                        "Dr. Smith",
                        "BrandX",
                        LocalDate.now().minusDays(30 + i),
                        true
                );
            }

            // When
            List<AppointmentViewDTO> firstPage = underTest.getNotifiedAppointments(1, 2);
            List<AppointmentViewDTO> secondPage = underTest.getNotifiedAppointments(2, 2);
            List<AppointmentViewDTO> thirdPage = underTest.getNotifiedAppointments(3, 2);

            // Then
            assertThat(firstPage).hasSize(2);
            assertThat(secondPage).hasSize(2);
            assertThat(thirdPage).hasSize(1);
        }

        @Test
        @DisplayName("Should return empty list when page index exceeds available data")
        void shouldReturnEmptyListWhenPageIndexExceedsData() {
            // Given
            createTestAppointment(
                    LocalDate.now().minusDays(60),
                    "Single notified",
                    "Dr. Smith",
                    "BrandX",
                    LocalDate.now().minusDays(30),
                    true
            );

            // When
            List<AppointmentViewDTO> emptyPage = underTest.getNotifiedAppointments(5, 10);

            // Then
            assertThat(emptyPage).isEmpty();
        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when pageIndex input is invalid")
        void shouldThrowIllegalArgumentExceptionWhenPageIndexInputIsInvalid() {

            assertThatException().isThrownBy( ()-> underTest.getNotifiedAppointments(0,5))
                    .isExactlyInstanceOf(IllegalArgumentException.class)
                    .withMessage("Sayfa numarası 1'den küçük olamaz!");


        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when pageSize input is invalid")
        void shouldThrowIllegalArgumentExceptionWhenPageSizeInputIsInvalid() {

            assertThatException().isThrownBy( ()-> underTest.getNotifiedAppointments(1,0))
                    .isExactlyInstanceOf(IllegalArgumentException.class)
                    .withMessage("Sayfa boyutu 1'den küçük olamaz!");


        }


    }



    @Nested
    @DisplayName("Appointment Reminder Tests")
    class AppointmentReminderTests {

        @Test
        @DisplayName("Should categorize pending appointments into alarmed and upcoming")
        void shouldCategorizePendingAppointments() {
            // Given
            LocalDate today = LocalDate.now();
            LocalDate checkDate = today.plusDays(7);

            // Alarmed: scheduled date is today or in the past
            createTestAppointment(
                    today.minusDays(30),
                    "Alarmed 1",
                    "Dr. Smith",
                    "BrandX",
                    today.minusDays(1), // Past
                    false
            );
            createTestAppointment(
                    today.minusDays(25),
                    "Alarmed 2",
                    "Dr. Jones",
                    "BrandY",
                    today, // Today
                    false
            );

            // Upcoming: scheduled date is in the future
            createTestAppointment(
                    today.minusDays(20),
                    "Upcoming 1",
                    "Dr. Brown",
                    "BrandZ",
                    checkDate,
                    false
            );
            createTestAppointment(
                    today.minusDays(15),
                    "Upcoming 2",
                    "Dr. White",
                    "BrandA",
                    checkDate,
                    false
            );

            // When
            AppointmentReminderSummaryDTO reminderAppointments = underTest.getReminderSummary(7);

            // Then
            assertThat(reminderAppointments.getAlarmedAppointments()).hasSize(2);
            assertThat(reminderAppointments.getUpcomingAppointments()).hasSize(2);
        }

        @Test
        @DisplayName("Should return only alarmed appointments when all are overdue")
        void shouldReturnOnlyAlarmedWhenAllOverdue() {
            // Given
            LocalDate today = LocalDate.now();
            createTestAppointment(
                    today.minusDays(30),
                    "Overdue 1",
                    "Dr. Smith",
                    "BrandX",
                    today.minusDays(5),
                    false
            );
            createTestAppointment(
                    today.minusDays(20),
                    "Overdue 2",
                    "Dr. Jones",
                    "BrandY",
                    today.minusDays(3),
                    false
            );

            // When
            AppointmentReminderSummaryDTO reminderAppointments = underTest.getReminderSummary(0);

            // Then
            assertThat(reminderAppointments.getAlarmedAppointments()).hasSize(2);
            assertThat(reminderAppointments.getUpcomingAppointments()).isEmpty();
        }

        @Test
        @DisplayName("Should sort appointments on the boundary dates into the right table")
        void shouldSortBoundaryDatesCorrectly() {
            // Given
            LocalDate today = LocalDate.now();
            createTestAppointment(today.minusDays(30), "Yesterday", "Dr. Smith", "BrandX", today.minusDays(1), false);
            createTestAppointment(today.minusDays(30), "Today", "Dr. Smith", "BrandX", today, false);
            createTestAppointment(today.minusDays(30), "Tomorrow", "Dr. Smith", "BrandX", today.plusDays(1), false);
            createTestAppointment(today.minusDays(30), "Last day", "Dr. Smith", "BrandX", today.plusDays(10), false);
            createTestAppointment(today.minusDays(30), "Too late", "Dr. Smith", "BrandX", today.plusDays(11), false);

            // When
            AppointmentReminderSummaryDTO reminderAppointments = underTest.getReminderSummary(10);

            // Then
            assertThat(reminderAppointments.getAlarmedAppointments())
                    .extracting(AlarmedAppointmentDTO::getDaysLeft)
                    .containsExactly((short) -1, (short) 0);
            assertThat(reminderAppointments.getUpcomingAppointments())
                    .extracting(UpcomingAppointmentDTO::getDaysLeft)
                    .containsExactly((short) 1, (short) 10);
        }

        @Test
        @DisplayName("Should return empty lists when no appointments scheduled")
        void shouldReturnEmptyListsWhenNoAppointments() {

            // When
            AppointmentReminderSummaryDTO reminderAppointments = underTest.getReminderSummary(7);

            // Then
            assertThat(reminderAppointments.getAlarmedAppointments()).isEmpty();
            assertThat(reminderAppointments.getUpcomingAppointments()).isEmpty();
        }
    }



    @Nested
    @DisplayName("Calculate Scheduled Date Tests")
    class CalculateScheduledDateTests {

        @Test
        @DisplayName("Should calculate scheduled date for initial appointment creation")
        void shouldCalculateScheduledDateForInitialCreation() {
            // Given
            LocalDate recordDate = LocalDate.of(2025, 1, 15);
            String daysToAdd = "30";

            // When
            LocalDate scheduledDate = underTest.calculateScheduledDate(
                    null,
                    recordDate,
                    null,
                    daysToAdd
            );

            // Then
            assertThat(scheduledDate).isEqualTo(LocalDate.of(2025, 2, 14));
        }

        @Test
        @DisplayName("Should preserve offset when updating appointment with shifted record date")
        void shouldPreserveOffsetWhenUpdatingAppointment() {
            // Given - Initial appointment: recordDate = Jan 1, scheduledDate = Jan 31 (30 days offset)
            LocalDate prevRecordDate = LocalDate.of(2025, 1, 1);
            LocalDate prevScheduledDate = LocalDate.of(2025, 1, 31);

            // When - Update recordDate to Jan 10 (9 days shift) with no manual adjustment
            LocalDate newRecordDate = LocalDate.of(2025, 1, 10);
            String manualAdjustment = "0";

            LocalDate calculatedScheduledDate = underTest.calculateScheduledDate(
                    prevRecordDate,
                    newRecordDate,
                    prevScheduledDate,
                    manualAdjustment
            );

            // Then - Should maintain 30-day offset + 9-day shift = Feb 9
            LocalDate expectedDate = LocalDate.of(2025, 2, 9);
            assertThat(calculatedScheduledDate).isEqualTo(expectedDate);
        }

        @Test
        @DisplayName("Should apply manual adjustment when updating appointment")
        void shouldApplyManualAdjustmentWhenUpdating() {
            // Given
            LocalDate prevRecordDate = LocalDate.of(2025, 1, 1);
            LocalDate prevScheduledDate = LocalDate.of(2025, 1, 31);
            LocalDate newRecordDate = LocalDate.of(2025, 1, 1); // No shift
            String manualAdjustment = "7"; // Add 7 days manually

            // When
            LocalDate calculatedScheduledDate = underTest.calculateScheduledDate(
                    prevRecordDate,
                    newRecordDate,
                    prevScheduledDate,
                    manualAdjustment
            );

            // Then - Should be original + manual adjustment = Feb 7
            LocalDate expectedDate = LocalDate.of(2025, 2, 7);
            assertThat(calculatedScheduledDate).isEqualTo(expectedDate);
        }

        @Test
        @DisplayName("Should handle negative manual adjustment")
        void shouldHandleNegativeManualAdjustment() {
            // Given
            LocalDate prevRecordDate = LocalDate.of(2025, 1, 1);
            LocalDate prevScheduledDate = LocalDate.of(2025, 1, 31);
            LocalDate newRecordDate = LocalDate.of(2025, 1, 1);
            String manualAdjustment = "-10"; // Subtract 10 days

            // When
            LocalDate calculatedScheduledDate = underTest.calculateScheduledDate(
                    prevRecordDate,
                    newRecordDate,
                    prevScheduledDate,
                    manualAdjustment
            );

            // Then
            LocalDate expectedDate = LocalDate.of(2025, 1, 21);
            assertThat(calculatedScheduledDate).isEqualTo(expectedDate);
        }

        @Test
        @DisplayName("Should handle combined record date shift and manual adjustment")
        void shouldHandleCombinedShiftAndAdjustment() {
            // Given - Original: Jan 1 -> Jan 31 (30 days)
            LocalDate prevRecordDate = LocalDate.of(2025, 1, 1);
            LocalDate prevScheduledDate = LocalDate.of(2025, 1, 31);
            LocalDate newRecordDate = LocalDate.of(2025, 1, 5); // +4 days shift
            String manualAdjustment = "3"; // +3 days manual

            // When
            LocalDate calculatedScheduledDate = underTest.calculateScheduledDate(
                    prevRecordDate,
                    newRecordDate,
                    prevScheduledDate,
                    manualAdjustment
            );

            // Then - 30 (initial) + 4 (shift) + 3 (manual) = Feb 7
            LocalDate expectedDate = LocalDate.of(2025, 2, 7);
            assertThat(calculatedScheduledDate).isEqualTo(expectedDate);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when record date is null")
        void shouldThrowExceptionWhenRecordDateIsNull() {
            // When/Then
            assertThatThrownBy(() -> underTest.calculateScheduledDate(
                    null,
                    null,
                    null,
                    "30"
            ))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Randevu tarihi boş bırakılamaz!");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when daysToAdd is not a number")
        void shouldThrowExceptionWhenDaysToAddIsInvalid() {
            // Given
            LocalDate recordDate = LocalDate.now();
            String invalidDaysToAdd = "abc";

            // When/Then
            assertThatThrownBy(() -> underTest.calculateScheduledDate(
                    null,
                    recordDate,
                    null,
                    invalidDaysToAdd
            ))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Eklenecek gün için rakam girmelisiniz.");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for special characters in daysToAdd")
        void shouldThrowExceptionForSpecialCharacters() {
            // Given
            LocalDate recordDate = LocalDate.now();

            // When/Then
            assertThatThrownBy(() -> underTest.calculateScheduledDate(
                    LocalDate.now(),
                    recordDate,
                    null,
                    "@A/"
            ))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Eklenecek gün için rakam girmelisiniz.");
        }
    }



    @Nested
    @DisplayName("Integration Scenario Tests")
    class IntegrationScenarioTests {

        @Test
        @DisplayName("Complete workflow: create, update, query, and delete appointment")
        void shouldHandleCompleteAppointmentWorkflow() {
            // Given - Create initial appointment
            LocalDate recordDate = LocalDate.now().minusDays(30);
            LocalDate scheduledDate = underTest.calculateScheduledDate(
                    null,
                    recordDate,
                    null,
                    "30"
            );
            AppointmentFormDTO initialForm = createAppointmentForm(
                    recordDate,
                    "Initial consultation",
                    "Dr. Smith",
                    "BrandX",
                    scheduledDate,
                    false
            );
            underTest.createAppointment(initialForm, testPatientId);

            // When - Query to get the appointment ID
            List<AppointmentViewDTO> appointments = underTest
                    .getAppointmentsForChosenRecordDate(recordDate);
            assertThat(appointments).hasSize(1);
            int appointmentId = appointments.getFirst().getId();

            // Then - Update the appointment
            LocalDate newScheduledDate = scheduledDate.plusDays(7);
            AppointmentFormDTO updatedForm = createAppointmentForm(
                    recordDate,
                    "Updated consultation",
                    "Dr. Jones",
                    "BrandY",
                    newScheduledDate,
                    false
            );
            underTest.updateAppointment(updatedForm, appointmentId);

            // Verify update
            AppointmentViewDTO updated = underTest.getAppointmentDetails(appointmentId);
            assertThat(updated.getDescription()).isEqualTo("Updated consultation");
            assertThat(updated.getDoctorName()).isEqualTo("Dr. Jones");

            // Finally - Delete the appointment
            underTest.deleteAppointment(appointmentId);
            Long count = underTest.getNumberOfAppointmentsByStatus(false);
            assertThat(count).isZero();
        }

        @Test
        @DisplayName("Multiple patients scenario: each should have independent appointments")
        void shouldHandleMultiplePatientsIndependently() {
            // Given
            int patient1Id = createTestPatient("11111111111", "Alice Johnson", "5551111111");
            int patient2Id = createTestPatient("22222222222", "Bob Williams", "5552222222");

            // When - Create appointments for both patients
            LocalDate today = LocalDate.now();
            AppointmentFormDTO patient1Appointment = createAppointmentForm(
                    today.minusDays(30),
                    "Alice appointment",
                    "Dr. Smith",
                    "BrandX",
                    today.plusDays(30),
                    false
            );
            AppointmentFormDTO patient2Appointment = createAppointmentForm(
                    today.minusDays(20),
                    "Bob appointment",
                    "Dr. Jones",
                    "BrandY",
                    today.plusDays(40),
                    false
            );

            underTest.createAppointment(patient1Appointment, patient1Id);
            underTest.createAppointment(patient2Appointment, patient2Id);

            // Then
            List<AppointmentViewDTO> aliceAppointments = underTest
                    .getAppointmentsForPatient(11111111111L, false);
            List<AppointmentViewDTO> bobAppointments = underTest
                    .getAppointmentsForPatient(22222222222L, false);

            assertThat(aliceAppointments).hasSize(1);
            assertThat(aliceAppointments.getFirst().getFullName()).isEqualTo("Alice Johnson");

            assertThat(bobAppointments).hasSize(1);
            assertThat(bobAppointments.getFirst().getFullName()).isEqualTo("Bob Williams");
        }

        @Test
        @DisplayName("Doctor scheduling conflict scenario: track overlapping appointments")
        void shouldTrackDoctorSchedulingConflicts() {
            // Given
            LocalDate conflictDate = LocalDate.now().plusDays(30);
            String doctorName = "Dr. Busy";

            // When - Schedule multiple appointments for same doctor on same date
            for (int i = 0; i < 3; i++) {
                createTestAppointment(
                        LocalDate.now().minusDays(60 + i),
                        "Patient " + (i + 1),
                        doctorName,
                        "BrandX",
                        conflictDate,
                        false
                );
            }

            // Then - Overlap count should reflect scheduling conflicts
            int overlapCount = underTest.getOverlapCountOnScheduledDate(
                    conflictDate,
                    doctorName
            );
            assertThat(overlapCount).isEqualTo(3);

            // When - Update one appointment to different date
            List<AppointmentViewDTO> appointments = underTest
                    .getAppointmentsForChosenRecordDate(LocalDate.now().minusDays(60));
            int firstAppointmentId = appointments.getFirst().getId();

            AppointmentFormDTO updatedForm = createAppointmentForm(
                    LocalDate.now().minusDays(60),
                    "Patient 1",
                    doctorName,
                    "BrandX",
                    conflictDate.plusDays(1), // Different date
                    false
            );
            underTest.updateAppointment(updatedForm, firstAppointmentId);

            // Then - Overlap count should decrease
            int newOverlapCount = underTest.getOverlapCountOnScheduledDate(
                    conflictDate,
                    doctorName
            );
            assertThat(newOverlapCount).isEqualTo(2);
        }

        @Test
        @DisplayName("Monthly calendar scenario: track all appointments in a month")
        void shouldTrackMonthlyCalendar() {
            // Given - March 2025
            YearMonth targetMonth = YearMonth.of(2025, 3);
            LocalDate marchFirst = targetMonth.atDay(1);

            // When - Create appointments on specific days
            int[] appointmentDays = {5, 12, 12, 19, 26}; // Note: day 12 appears twice
            for (int day : appointmentDays) {
                createTestAppointment(
                        marchFirst.plusDays(day - 1),
                        "Appointment on day " + day,
                        "Dr. Smith",
                        "BrandX",
                        marchFirst.plusDays(day + 29),
                        false
                );
            }

            // Then - Registered days should be unique
            HashSet<Integer> registeredDays = underTest
                    .getRegisteredDaysOfTheMonthAsInteger(targetMonth);

            assertThat(registeredDays)
                    .hasSize(4)
                    .containsExactlyInAnyOrder(5, 12, 19, 26);

            // And - Should be able to query appointments for specific day
            List<AppointmentViewDTO> day12Appointments = underTest
                    .getAppointmentsForChosenRecordDate(marchFirst.plusDays(11));
            assertThat(day12Appointments).hasSize(2);
        }

        @Test
        @DisplayName("Status transition scenario: track completion workflow")
        void shouldTrackCompletionWorkflow() {
            // Given - Create 5 pending appointments
            for (int i = 1; i <= 5; i++) {
                createTestAppointment(
                        LocalDate.now().minusDays(60 + i),
                        "Appointment " + i,
                        "Dr. Smith",
                        "BrandX",
                        LocalDate.now().minusDays(30 + i),
                        false
                );
            }

            // Initial state
            Long initialPending = underTest.getNumberOfAppointmentsByStatus(false);
            Long initialCompleted = underTest.getNumberOfAppointmentsByStatus(true);
            assertThat(initialPending).isEqualTo(5L);
            assertThat(initialCompleted).isZero();

            // When - Mark 3 appointments as completed
            List<AppointmentViewDTO> pendingAppointments = underTest
                    .getAppointmentsForPatient(12345678901L, false);

            for (int i = 0; i < 3; i++) {
                AppointmentViewDTO appointment = pendingAppointments.get(i);
                AppointmentFormDTO completedForm = createAppointmentForm(
                        appointment.getRecordDate(),
                        appointment.getDescription(),
                        appointment.getDoctorName(),
                        appointment.getImplantBrand(),
                        appointment.getScheduledDate(),
                        true // Mark as completed
                );
                underTest.updateAppointment(completedForm, appointment.getId());
            }

            // Then
            Long finalPending = underTest.getNumberOfAppointmentsByStatus(false);
            Long finalCompleted = underTest.getNumberOfAppointmentsByStatus(true);
            assertThat(finalPending).isEqualTo(2L);
            assertThat(finalCompleted).isEqualTo(3L);

            // And - Completed appointments should appear in notified list
            List<AppointmentViewDTO> notifiedAppointments = underTest
                    .getNotifiedAppointments(1, 10);
            assertThat(notifiedAppointments).hasSize(3);
        }
    }



    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should wrap exception in ServiceException during create")
        void shouldWrapExceptionsDuringCreate() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();
            AppointmentFormDTO formDTO = createAppointmentForm(
                    LocalDate.now(),
                    "Test",
                    "Dr. Test",
                    "Brand",
                    LocalDate.now().plusDays(1),
                    false
            );

            // When/Then
            assertThatThrownBy(() -> brokenService.createAppointment(formDTO, 1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu oluşturulurken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during update")
        void shouldWrapExceptionsDuringUpdate() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();
            AppointmentFormDTO formDTO = createAppointmentForm(
                    LocalDate.now(),
                    "Test",
                    "Dr. Test",
                    "Brand",
                    LocalDate.now().plusDays(1),
                    false
            );

            // When/Then
            assertThatThrownBy(() -> brokenService.updateAppointment(formDTO, 1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu güncellenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during delete")
        void shouldWrapExceptionsDuringDelete() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.deleteAppointment(1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu silinirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during count query")
        void shouldWrapExceptionsDuringCountQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getNumberOfAppointmentsByStatus(true))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu sayısı yüklenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during date query")
        void shouldWrapExceptionsDuringDateQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getAppointmentsForChosenRecordDate(LocalDate.now()))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Seçili gün için randevular yüklenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during patient query")
        void shouldWrapExceptionsDuringPatientQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getAppointmentsForPatient(12345678901L, false))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Hastaya ait randevular yüklenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during notified query")
        void shouldWrapExceptionsDuringNotifiedQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getNotifiedAppointments(1, 10))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Bitmiş randevular yüklenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during registered days query")
        void shouldWrapExceptionsDuringRegisteredDaysQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getRegisteredDaysOfTheMonthAsInteger(YearMonth.now()))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Seçili ay için kayıtlı günler yüklenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during reminder appointments query")
        void shouldWrapExceptionsDuringReminderAppointmentsQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getReminderSummary(7))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Yaklaşan ve alarmlı  randevular yüklenirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during overlap query")
        void shouldWrapExceptionsDuringOverlapQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getOverlapCountOnScheduledDate(
                    LocalDate.now(),
                    "Dr. Test"
            ))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu çakışması kontrol edilirken");
        }

        @Test
        @DisplayName("Should wrap exception in ServiceException during appointment details query")
        void shouldWrapExceptionsDuringAppointmentDetailsQuery() {
            // Given
            AppointmentServiceImpl brokenService = createBrokenService();

            // When/Then
            assertThatThrownBy(() -> brokenService.getAppointmentDetails(1))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("Randevu bilgisi yüklenirken");
        }
    }


    // Creates a test patient in the database
    private int createTestPatient(String citizenNumber, String fullName, String phoneNumber) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Patient patient = new Patient(citizenNumber, fullName, phoneNumber);
            em.persist(patient);
            tx.commit();
            return patient.getId();
        }
    }

    // Creates a test appointment and returns its ID

    private int createTestAppointment(
            LocalDate recordDate,
            String description,
            String doctorName,
            String implantBrand,
            LocalDate scheduledDate,
            boolean status) {

        AppointmentFormDTO formDTO = createAppointmentForm(
                recordDate,
                description,
                doctorName,
                implantBrand,
                scheduledDate,
                status
        );

        return underTest.createAppointment(formDTO, testPatientId);

    }


    // Creates an AppointmentFormDTO with given parameters
    private AppointmentFormDTO createAppointmentForm(
            LocalDate recordDate,
            String description,
            String doctorName,
            String implantBrand,
            LocalDate scheduledDate,
            boolean status) {

        return new AppointmentFormDTO(
                recordDate,
                description,
                doctorName,
                implantBrand,
                scheduledDate,
                status
        );
    }


    // Creates a service with closed EntityManagerFactory for error testing
    private AppointmentServiceImpl createBrokenService() {
        EntityManagerFactory brokenEmf = Persistence.createEntityManagerFactory("broken");
        brokenEmf.close();
        TransactionRunner brokenTxRunner = new TransactionRunner(brokenEmf);
        return new AppointmentServiceImpl(brokenTxRunner, appointmentRepository);
    }

    // Cleans all test data from the database

    private void cleanDatabase() {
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
}