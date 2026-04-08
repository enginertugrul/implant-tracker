package com.avalansheee.patient_reminder_logger.service.appointment;

import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.*;
import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.appointment.IAppointmentRepository;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.FlushModeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;



public class AppointmentServiceImpl implements IAppointmentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    private final EntityManagerFactory emf;
    private final IAppointmentRepository appointmentRepository;

    public AppointmentServiceImpl(EntityManagerFactory emf, IAppointmentRepository appointmentRepository) {
        this.emf = emf;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public int createAppointment(AppointmentFormDTO appointmentFormDTO, int patientId) {

        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();


        Patient patientProxy = em.getReference(Patient.class, patientId);

            Appointment appointment = new Appointment(
                    appointmentFormDTO.getDescription(),
                    appointmentFormDTO.getRecordDate(),
                    appointmentFormDTO.getDoctorName(),
                    appointmentFormDTO.getImplantBrand(),
                    appointmentFormDTO.getStatus(),
                    appointmentFormDTO.getScheduledDate(),
                    patientProxy
            );


            appointmentRepository.save(appointment, em);
            tx.commit();

            return appointment.getId();

        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (RuntimeException re) {
            LOGGER.error("Failed to create an Appointment", re);
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Randevu oluşturulurken");
        }

    }

    @Override
    public void deleteAppointment(Integer appointmentId) {

        EntityTransaction tx = null;
        try(EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            appointmentRepository.delete(appointmentId,em);
            tx.commit();

        } catch (RuntimeException re) {
            LOGGER.error("Failed to delete an Appointment", re);
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Randevu silinirken");
        }
    }

    @Override
    public Long getNumberOfAppointmentsByStatus(Boolean status) {
        try (EntityManager em = emf.createEntityManager()) {
            return appointmentRepository.countByStatus(status,em);
        } catch (RuntimeException re) {
            LOGGER.error("Failed to count appointments by status", re);
            throw new ServiceException("Randevu sayısı yüklenirken");
        }

    }


    @Override
    public void updateAppointment(AppointmentFormDTO updatedAppointmentForm, int appointmentId) {

        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            em.setFlushMode(FlushModeType.COMMIT);
            tx = em.getTransaction();
            tx.begin();
            Appointment updatedAppointment = appointmentRepository.getById(appointmentId, em);

            updatedAppointment.modifyAppointmentFields(updatedAppointmentForm.getDescription(),
                    updatedAppointmentForm.getRecordDate(),
                    updatedAppointmentForm.getDoctorName(),
                    updatedAppointmentForm.getImplantBrand(),
                    updatedAppointmentForm.getStatus(),
                    updatedAppointmentForm.getScheduledDate());

            appointmentRepository.update(updatedAppointment, em);
            tx.commit();

        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (RuntimeException re) {
            LOGGER.error("Failed to update an Appointment", re);
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Randevu güncellenirken");
        }

    }

    @Override
    public List<AppointmentViewDTO> getAppointmentsForChosenRecordDate(LocalDate chosenRecordDate) {

        try (EntityManager em = emf.createEntityManager()) {
            List<Appointment> appointments = appointmentRepository.getAppointmentsForRecordDate(chosenRecordDate,em);
            return appointments.stream().map( appointment -> new AppointmentViewDTO(
                    appointment.getId(),
                    appointment.getDescription(),
                    appointment.getRecordDate(),
                    appointment.getDoctorName(),
                    appointment.getImplantBrand(),
                    appointment.getScheduledDate(),
                    appointment.getStatus(),
                    appointment.getPatient().getFullName(),
                    appointment.getPatient().getPhoneNumber(),
                    appointment.getPatient().getCitizenNumber()))
                    .toList();
        } catch (RuntimeException re) {
            LOGGER.error("Failed to get appointments for chosen record date", re);
            throw new ServiceException("Seçili gün için randevular yüklenirken");
        }
    }

    @Override
    public List<AppointmentViewDTO> getAppointmentsForPatient(Long citizenNumber, boolean status) {
        try(EntityManager em = emf.createEntityManager()){
            List<Appointment> appointmentList = appointmentRepository.getAppointmentsForPatient(citizenNumber,status,em);
            return appointmentList.stream().map( appointment -> new AppointmentViewDTO(
                    appointment.getId(),
                    appointment.getDescription(),
                    appointment.getRecordDate(),
                    appointment.getDoctorName(),
                    appointment.getImplantBrand(),
                    appointment.getScheduledDate(),
                    appointment.getStatus(),
                    appointment.getPatient().getFullName(),
                    appointment.getPatient().getPhoneNumber(),
                    appointment.getPatient().getCitizenNumber()))
                    .toList();
        }catch (RuntimeException re) {
            LOGGER.error("Failed to get appointments for patient", re);
            throw new ServiceException("Hastaya ait randevular yüklenirken");
        }
    }

    @Override
    public List<AppointmentViewDTO> getNotifiedAppointments(int pageIndex, int pageSize) {

        if (pageIndex < 1) {
            LOGGER.warn("pageIndex parameter is smaller than 1 while getting notified appointments");
            throw new IllegalArgumentException("Sayfa numarası 1'den küçük olamaz!");
        }

        if (pageSize < 1) {
            LOGGER.warn("pageSize parameter is smaller than 1 while getting notified appointments");
            throw new IllegalArgumentException("Sayfa boyutu 1'den küçük olamaz!");
        }

        List<Appointment> notifiedAppointments;

        try(EntityManager em = emf.createEntityManager()) {
            notifiedAppointments = appointmentRepository.getNotifiedAppointments(pageIndex, pageSize, em);
            return notifiedAppointments.stream().map(appointment -> new AppointmentViewDTO(
                    appointment.getId(),
                    appointment.getDescription(),
                    appointment.getRecordDate(),
                    appointment.getDoctorName(),
                    appointment.getImplantBrand(),
                    appointment.getScheduledDate(),
                    appointment.getStatus(),
                    appointment.getPatient().getFullName(),
                    appointment.getPatient().getPhoneNumber(),
                    appointment.getPatient().getCitizenNumber()))
                    .toList();
        }catch(RuntimeException re){
            LOGGER.error("Failed to get notified appointments", re);
            throw new ServiceException("Bitmiş randevular yüklenirken");
        }

    }

    @Override
    public HashSet<Integer> getRegisteredDaysOfTheMonthAsInteger(YearMonth yearMonth) {

        if(yearMonth == null) {
            LOGGER.warn("yearMonth parameter is null while getting the registered appointments of the month");
            throw new IllegalArgumentException("Tarih bilgisi boş olamaz.");
        }
        LocalDate firstDayOfMonth = yearMonth.atDay(1);
        LocalDate lastDayOfMonth = yearMonth.atDay(yearMonth.lengthOfMonth());


        try (EntityManager em = emf.createEntityManager()) {
            List<LocalDate> registeredDaysOfTheMonth = appointmentRepository.getRegisteredDaysOfTheMonth(firstDayOfMonth, lastDayOfMonth, em);
            return registeredDaysOfTheMonth.stream()
                    .map(LocalDate::getDayOfMonth).collect(Collectors.toCollection(HashSet::new));
        } catch (RuntimeException re) {
            LOGGER.error("Failed to get registered appointments of the month as integer", re);
            throw new ServiceException("Seçili ay için kayıtlı günler yüklenirken");
        }

    }



    @Override
    public AppointmentReminderSummaryDTO getReminderSummary(int daysLookAhead) {

        try (EntityManager em = emf.createEntityManager()){

            LocalDate today = LocalDate.now();

            List<Appointment> pendingAppointments =  appointmentRepository.getPendingAppointmentsUpTo(today.plusDays(daysLookAhead),em);
            List<AlarmedAppointmentDTO> alarmedAppointments = new ArrayList<>();
            List<UpcomingAppointmentDTO> upcomingAppointments = new ArrayList<>();

            for (Appointment appt : pendingAppointments) {
                if (!appt.getScheduledDate().isAfter(today)) {
                    AlarmedAppointmentDTO alarmedDTO = new AlarmedAppointmentDTO(appt.getId(),
                            appt.getRecordDate(),
                            appt.getPatient().getFullName()
                            , appt.getDescription()
                            , appt.getPatient().getPhoneNumber()
                            ,appt.calculateRemainingForScheduleDate());
                    alarmedAppointments.add(alarmedDTO);
                } else {
                    UpcomingAppointmentDTO upcomingAppointmentDTO = new UpcomingAppointmentDTO(appt.getId(),
                            appt.getRecordDate(),
                            appt.getPatient().getFullName(),
                            appt.calculateRemainingForScheduleDate());
                    upcomingAppointments.add(upcomingAppointmentDTO);
                }
            }

            return new AppointmentReminderSummaryDTO(alarmedAppointments,upcomingAppointments);

        } catch (RuntimeException re) {
            LOGGER.error("Failed to get reminder summary", re);
            throw new ServiceException("Yaklaşan ve alarmlı  randevular yüklenirken");
        }
    }

    @Override
    public int getOverlapCountOnScheduledDate(LocalDate scheduledDate, String doctorName) {

        try (EntityManager em = emf.createEntityManager()) {
            return appointmentRepository.getOverlapCount(scheduledDate,doctorName,em).intValue();
        }catch (RuntimeException re) {
            LOGGER.error("Failed to count overlaps for an appointment", re);
            throw new ServiceException("Randevu çakışması kontrol edilirken");
        }
    }


    @Override
    public LocalDate calculateScheduledDate(LocalDate prevRecordDate, LocalDate recordDate, LocalDate prevScheduledDate, String daysToAddString) {

        if (recordDate == null) {
            LOGGER.warn("recordDate parameter is null while calculating the scheduledDate");
            throw new IllegalArgumentException("Randevu tarihi boş bırakılamaz!");
        }

        int daysToAdd;
        try {
            daysToAdd = Integer.parseInt(daysToAddString);
        }catch (NumberFormatException e) {
            LOGGER.warn("Invalid daysToAdd parameter obtained from user input while calculating scheduledDate");
            throw new IllegalArgumentException("Eklenecek gün için rakam girmelisiniz.");
        }



        if (prevRecordDate == null || prevScheduledDate == null) { // If there are no previous dates, that's the initial scheduling for that appointment:
            return recordDate.plusDays(daysToAdd); // Just adding integer input to recordDate to obtain scheduledDate, which is going to apply the offset between recordDate and scheduledDate.
        } else {
            // If not, that's not initial scheduling for that appointment, in other words, this is an alteration operation.

            int initialDaysToAdd = (int) ChronoUnit.DAYS.between(prevRecordDate, prevScheduledDate); // To preserve the offset applied on initial scheduling.
            int recordDateShift = (int) ChronoUnit.DAYS.between(prevRecordDate, recordDate); // To determine how many days has been shifted between recordDates.
            // -int daysToAdd : is manual adjustment provided by the user.

            return prevRecordDate.plusDays(initialDaysToAdd) // This keeps the schedule consistent with the original offset while allowing relative shifts and manual adjustments.
                    .plusDays(recordDateShift)
                    .plusDays(daysToAdd);
        }

    }

    @Override
    public AppointmentViewDTO getAppointmentDetails(int appointmentId) {
        try(EntityManager em = emf.createEntityManager()) {
            Appointment appointment = appointmentRepository.getById(appointmentId,em);
            return new AppointmentViewDTO(appointment.getId(),
                    appointment.getDescription(),
                    appointment.getRecordDate(),
                    appointment.getDoctorName(),
                    appointment.getImplantBrand(),
                    appointment.getScheduledDate(),
                    appointment.getStatus(),
                    appointment.getPatient().getFullName(),
                    appointment.getPatient().getPhoneNumber(),
                    appointment.getPatient().getCitizenNumber());
        }catch (RuntimeException re) {
            LOGGER.error("Failed to get appointment details", re);
            throw new ServiceException("Randevu bilgisi yüklenirken");
        }
    }


}
