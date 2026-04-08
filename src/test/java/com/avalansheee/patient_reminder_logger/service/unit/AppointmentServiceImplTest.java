package com.avalansheee.patient_reminder_logger.service.unit;

import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AlarmedAppointmentDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentReminderSummaryDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.UpcomingAppointmentDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.appointment.IAppointmentRepository;
import com.avalansheee.patient_reminder_logger.service.appointment.AppointmentServiceImpl;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.FlushModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {


    @Mock
    private EntityManagerFactory emfMock;
    @Mock
    private IAppointmentRepository repoMock;
    @Mock
    private EntityManager emMock;
    @Mock
    private EntityTransaction txMock;


    @InjectMocks
    private AppointmentServiceImpl underTest;

    private final AppointmentFormDTO defaultAppointmentFormDTO = new AppointmentFormDTO(LocalDate.now(),"Some description","Some Doctor","Some Brand", LocalDate.now().plusDays(6),false);
    private final Patient patient = new Patient("12345678901","John Doe","1234567890");


    @BeforeEach
    void setUp() {
        lenient().when(emfMock.createEntityManager()).thenReturn(emMock);
        lenient().when(emMock.getTransaction()).thenReturn(txMock);
    }


    @Nested
    @DisplayName("Appointment Create Tests")
    class AppointmentCreateTests {


        @Test
        @DisplayName("Should create the appointment successfully when valid inputs provided")
        void create_whenValidInput_thenCreatesAppointment() {

            // Given
            AppointmentFormDTO appointmentFormDTO = new AppointmentFormDTO(LocalDate.now(),"Initial consultation","Doctor X","Brand X",LocalDate.now().plusDays(60),false);
            int patientId = 1;

            // When
            ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
            InOrder inOrder = inOrder(emfMock, emMock,repoMock,txMock);
            doReturn(patient).when(emMock).getReference(Patient.class,patientId);

            doAnswer(invocation -> {
                Appointment saved = invocation.getArgument(0);
                try {
                    Field idField = Appointment.class.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(saved, 42); // set any non-null id
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException("Failed to set id via reflection", e);
                }
                return null;
            }).when(repoMock).save(any(Appointment.class), eq(emMock));
            underTest.createAppointment(appointmentFormDTO,patientId);



            // Then
            inOrder.verify(emfMock).createEntityManager();
            inOrder.verify(emMock).getTransaction();
            inOrder.verify(txMock).begin();
            inOrder.verify(emMock).getReference(Patient.class,patientId);
            inOrder.verify(repoMock).save(captor.capture(),eq(emMock));
            inOrder.verify(txMock).commit();

            Appointment capturedAppointment = captor.getValue();
            assertCapturedEntityIsEqualToFormDTO(capturedAppointment, appointmentFormDTO);

        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during createAppointment()")
        void create_whenUnexpected_thenThrowsServiceException() {

            try(MockedStatic<JPAUtil> jpaUtilMock = Mockito.mockStatic(JPAUtil.class)) {
                doThrow(new RuntimeException()).when(emMock).getReference(any(),anyInt());
                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( ()-> underTest.createAppointment(defaultAppointmentFormDTO,1));

                jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock) , times(1) );
            }

            verify(txMock).begin();
            verify(txMock,never()).commit();
        }




    }




    @Nested
    @DisplayName("Appointment Delete Tests")
    class AppointmentDeleteTests {


        @Test
        @DisplayName("Should successfully delete the Appointment when exists")
        void delete_whenAppointmentExists_thenItsDeleted() {

            doNothing().when(repoMock).delete(anyInt(),eq(emMock));
            underTest.deleteAppointment(3);

            verify(txMock).begin();
            verify(txMock).commit();
        }



        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during deleteAppointment()")
        void delete_whenUnexpected_thenThrowsServiceException() {

            try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
                doThrow(new RuntimeException()).when(repoMock).delete(anyInt(),eq(emMock));
                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( ()-> underTest.deleteAppointment(3));
                jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock) , times(1) );
            }
            verify(txMock).begin();
            verify(txMock,never()).commit();

        }

    }


    @Nested
    @DisplayName("Appointment Update Tests")
    class AppointmentUpdateTests {

        @Test
        @DisplayName("Should update the Appointment when form inputs are valid")
        void update_whenValidInput_thenAppointmentUpdated() {

            // Given
            Appointment appointmentSpy = spy(new Appointment("1st consultation",LocalDate.now(),"Doctor X", "Brand X", false, LocalDate.now().plusDays(14),patient));
            AppointmentFormDTO updatedAppointmentFormDTO = new AppointmentFormDTO(LocalDate.now(),"First consultation","Doctor Y","Brand Y",LocalDate.now().plusDays(17),false);
            int appointmentIdToUpdate = 1;
            InOrder inOrder = inOrder(emfMock,emMock,repoMock,txMock,appointmentSpy);
            ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
            when(repoMock.getById(eq(appointmentIdToUpdate), eq(emMock))).thenReturn(appointmentSpy);

            // When
            underTest.updateAppointment(updatedAppointmentFormDTO, appointmentIdToUpdate);


            // Then
            inOrder.verify(emfMock).createEntityManager();
            inOrder.verify(emMock).setFlushMode(FlushModeType.COMMIT);
            inOrder.verify(emMock).getTransaction();
            inOrder.verify(txMock).begin();
            inOrder.verify(repoMock).getById(eq(appointmentIdToUpdate), eq(emMock));
            inOrder.verify(appointmentSpy).modifyAppointmentFields("First consultation",LocalDate.now(),"Doctor Y","Brand Y",false,LocalDate.now().plusDays(17));
            inOrder.verify(repoMock).update(captor.capture(), eq(emMock));
            inOrder.verify(txMock).commit();
            Appointment updated = captor.getValue();

            assertCapturedEntityIsEqualToFormDTO(updated,updatedAppointmentFormDTO);


        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when formDTO has invalid input")
        void update_whenInvalidInput_thenThrowsIllegalArgumentException() {

            // Given
            int appointmentIdToUpdate = 1;
            Appointment appointment = new Appointment("1st consultation",LocalDate.now(),"Doctor X", "Brand X", false, LocalDate.now().plusDays(14),patient);
            AppointmentFormDTO invalidFormDTO = new AppointmentFormDTO(null,"First consultation","Doctor Y","Brand Y",LocalDate.now().plusDays(17),false);
            when(repoMock.getById(eq(appointmentIdToUpdate), eq(emMock))).thenReturn(appointment);

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.updateAppointment(invalidFormDTO, appointmentIdToUpdate));

            verify(txMock,never()).commit();

        }


        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during updateAppointment()")
        void update_whenUnexpected_thenThrowsServiceException() {

            try (MockedStatic<JPAUtil> jpaUtilMock = mockStatic(JPAUtil.class)) {
                doThrow(new RuntimeException()).when(repoMock).getById(anyInt(),eq(emMock));
                assertThatExceptionOfType(ServiceException.class)
                        .isThrownBy( ()-> underTest.updateAppointment(defaultAppointmentFormDTO,3));
                jpaUtilMock.verify( ()-> JPAUtil.rollBackTransaction(txMock) , times(1) );
            }
            verify(txMock).begin();
            verify(txMock,never()).commit();

        }


    }



    @Nested
    @DisplayName("Appointment Reminder Tests")
    class AppointmentReminderTests {



        @Test
        @DisplayName("Should return AppointmentReminderSummaryDTO that contains List of alarmed and upcoming appointments")
        void getReminderSummary_whenRequested_thenReturnsAppointmentReminderSummary() {

            // Given
            LocalDate today = LocalDate.now();
            int daysLookAhead = 10;
            int totalDailyAppointments = 10;
            int expectedAlarmedAppointmentCount = 4;
            List<Appointment> appointments = new ArrayList<>();

            for (int i = 1; i <= totalDailyAppointments ; i++) {
                LocalDate scheduledDate = i <= expectedAlarmedAppointmentCount ? today.minusDays(i) : today.plusDays(i);
                Appointment appointment = new Appointment(i+". visit",today.minusDays(50),"Doctor"+i,"Brand"+i,false,scheduledDate,patient);
                try {
                    Field idField = Appointment.class.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(appointment,i);
                }catch (Exception e) {
                    throw new RuntimeException();
                }

                appointments.add(appointment);
            }

            when(repoMock.getPendingAppointmentsUpTo(eq(today.plusDays(daysLookAhead)),eq(emMock))).thenReturn(appointments);


            // When
            AppointmentReminderSummaryDTO appointmentReminderSummaryDTO = underTest.getReminderSummary(daysLookAhead);
            List<AlarmedAppointmentDTO> alarmedAppointmentDTOs = appointmentReminderSummaryDTO.getAlarmedAppointments();
            List<UpcomingAppointmentDTO> upcomingAppointmentDTOS = appointmentReminderSummaryDTO.getUpcomingAppointments();


            // Then
            assertThat(alarmedAppointmentDTOs)
                    .hasSize(expectedAlarmedAppointmentCount)
                    .extracting(AlarmedAppointmentDTO::getDaysLeft).containsExactly(-1L,-2L,-3L,-4L);

            assertThat(upcomingAppointmentDTOS)
                    .hasSize(totalDailyAppointments - expectedAlarmedAppointmentCount)
                    .extracting(UpcomingAppointmentDTO::getDaysLeft).containsExactly(5L,6L,7L,8L,9L,10L);


        }



        @Test
        @DisplayName("Should throw ServiceException when unexpected exception occurs during getReminderSummary()")
        void getReminderSummary_whenUnexpected_thenThrowsServiceException() {

            doThrow(new RuntimeException()).when(repoMock).getPendingAppointmentsUpTo(any(),eq(emMock));

            assertThatExceptionOfType(ServiceException.class)
                    .isThrownBy( ()-> underTest.getReminderSummary(5))
                    .withMessageContaining("Yaklaşan ve alarmlı  randevular yüklenirken");


        }



    }


    @Nested
    @DisplayName("Appointment Scheduled Date Calculation Tests")
    class AppointmentDateCalculationTests {


        @Test
        @DisplayName("Should calculate the scheduledDate correctly when user creates the appointment")
        void calculateScheduledDate_whenForInsertion_thenReturnsCalculatedScheduledDate() {

            LocalDate recordDate = LocalDate.now();
            String daysToAddString = "15";

            LocalDate scheduledDate = underTest.calculateScheduledDate(null,recordDate,null,daysToAddString);
            assertThat(scheduledDate).isEqualTo(LocalDate.now().plusDays(15));

        }


        @Test
        @DisplayName("Should throw IllegalArgumentException when parameters have invalid input")
        void calculateScheduledDate_whenInvalidInput_thenThrowsIllegalArgumentException() {

            LocalDate prevRecordDate = LocalDate.now();
            LocalDate recordDate = LocalDate.now();
            LocalDate prevScheduledDate = LocalDate.now().plusDays(25);

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.calculateScheduledDate(prevRecordDate,recordDate,prevScheduledDate,null))
                    .withMessageContaining("Eklenecek gün için rakam girmelisiniz.");

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.calculateScheduledDate(prevRecordDate,recordDate,prevScheduledDate,"Sqws"))
                    .withMessageContaining("Eklenecek gün için rakam girmelisiniz.");

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.calculateScheduledDate(prevRecordDate,recordDate,prevScheduledDate,"@!"))
                    .withMessageContaining("Eklenecek gün için rakam girmelisiniz.");


            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy( ()-> underTest.calculateScheduledDate(prevRecordDate,null,prevScheduledDate,"4"))
                    .withMessageContaining("Randevu tarihi boş bırakılamaz!");

        }



        @Test
        @DisplayName("Should calculate scheduledDate correctly when user updates the existing appointment")
        void calculateScheduledDate_whenForAlteration_thenReturnsCalculatedScheduledDate() {

            LocalDate prevRecordDate = LocalDate.now(); // User did set the recordDate as today while creating the appointment.
            LocalDate prevScheduledDate = prevRecordDate.plusDays(30); // User did set the daysToAlarm to "30" while creating the appointment.
            LocalDate recordDate = prevRecordDate.minusDays(3); // User changes the recordDate to 3 days earlier while updating the appointment.
            String daysToAddString = "7"; // User decides to add 7 more days to scheduledDate to delay the alarm.

                                                        // Thus , new alarm is calculated via 30 - 3 + 7 = 34
            assertThat(underTest.calculateScheduledDate(prevRecordDate,recordDate,prevScheduledDate,daysToAddString))
                    .isEqualTo(LocalDate.now().plusDays(34));


                                                                             // 30 -3 -7 = 20
            assertThat(underTest.calculateScheduledDate(prevRecordDate,recordDate,prevScheduledDate,"-7"))
                    .isEqualTo(LocalDate.now().plusDays(20));

        }



    }







    // Helper method for argumentCaptor verification
    private void assertCapturedEntityIsEqualToFormDTO(Appointment capturedAppointment, AppointmentFormDTO appointmentFormDTO) {
        assertThat(capturedAppointment.getRecordDate()).isEqualTo(appointmentFormDTO.getRecordDate());
        assertThat(capturedAppointment.getDescription()).isEqualTo(appointmentFormDTO.getDescription());
        assertThat(capturedAppointment.getDoctorName()).isEqualTo(appointmentFormDTO.getDoctorName());
        assertThat(capturedAppointment.getImplantBrand()).isEqualTo(appointmentFormDTO.getImplantBrand());
        assertThat(capturedAppointment.getScheduledDate()).isEqualTo(appointmentFormDTO.getScheduledDate());
        assertThat(capturedAppointment.getStatus()).isEqualTo(appointmentFormDTO.getStatus());
        assertThat(capturedAppointment.getPatient()).isEqualTo(patient);
    }




}