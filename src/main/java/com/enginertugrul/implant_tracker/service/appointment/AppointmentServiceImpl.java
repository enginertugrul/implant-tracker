package com.enginertugrul.implant_tracker.service.appointment;

import com.enginertugrul.implant_tracker.transaction.TransactionRunner;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.appointment.*;
import com.enginertugrul.implant_tracker.model.entity.Appointment;
import com.enginertugrul.implant_tracker.model.entity.Patient;
import com.enginertugrul.implant_tracker.repository.appointment.IAppointmentRepository;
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


/**
 * Implements the {@link IAppointmentService} contract for appointment persistence, queries, and reminder aggregation.
 * <p>
 * Coordinates transactional boundaries through {@link com.enginertugrul.implant_tracker.transaction.TransactionRunner}
 * and delegates persistence operations to {@link com.enginertugrul.implant_tracker.repository.appointment.IAppointmentRepository},
 * translating unexpected failures into {@link com.enginertugrul.implant_tracker.exception.ServiceException} in line with the
 * service contract.
 * <p>
 * Builds view projections such as {@link com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentViewDTO},
 * {@link com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentReminderSummaryDTO},
 * and {@link com.enginertugrul.implant_tracker.model.dto.appointment.AlarmedAppointmentDTO} from
 * {@link com.enginertugrul.implant_tracker.model.entity.Appointment} and related {@link Patient} data.
 *
 * @implNote The implementation runs repository calls inside {@code TransactionRunner} callbacks, uses read-only transactions
 * where appropriate, and logs operational outcomes with {@link org.slf4j.Logger}.
 *
 * @see IAppointmentService
 * @see com.enginertugrul.implant_tracker.repository.appointment.IAppointmentRepository
 * @see com.enginertugrul.implant_tracker.transaction.TransactionRunner
 * @see com.enginertugrul.implant_tracker.model.entity.Appointment
 */
public class AppointmentServiceImpl implements IAppointmentService {


    private static final Logger LOGGER = LoggerFactory.getLogger(AppointmentServiceImpl.class);


    private final TransactionRunner txRunner;
    private final IAppointmentRepository appointmentRepository;



    public AppointmentServiceImpl(TransactionRunner txRunner, IAppointmentRepository appointmentRepository) {
        this.txRunner = txRunner;
        this.appointmentRepository = appointmentRepository;
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public int createAppointment(AppointmentFormDTO appointmentFormDTO, int patientId) {

        try {

            return txRunner.executeInTransaction(em -> {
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
                return appointment.getId();
            });


        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (RuntimeException re) {
            LOGGER.error("Failed to create an Appointment", re);
            throw new ServiceException("Randevu oluşturulurken");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteAppointment(int appointmentId) {

        try {
            txRunner.executeInTransaction(em -> {
                Appointment appointmentToBeDeleted = appointmentRepository.getById(appointmentId, em);
                if (appointmentToBeDeleted == null) {
                    LOGGER.warn("Appointment with id: {} couldn't be found", appointmentId);
                    throw new IllegalArgumentException("Silinecek randevu bulunamadı.");
                }
                appointmentRepository.delete(appointmentToBeDeleted, em);
                return null;
            });

        } catch (RuntimeException re) {
            LOGGER.error("Failed to delete an Appointment", re);
            throw new ServiceException("Randevu silinirken");
        }
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public Long getNumberOfAppointmentsByStatus(boolean status) {
        try {
            return txRunner.executeReadOnly( em-> appointmentRepository.countByStatus(status,em));
        } catch (RuntimeException re) {
            LOGGER.error("Failed to count appointments by status", re);
            throw new ServiceException("Randevu sayısı yüklenirken");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public void updateAppointment(AppointmentFormDTO updatedAppointmentForm, int appointmentId) {

        try {
            txRunner.executeInTransaction( em-> {
                em.setFlushMode(FlushModeType.COMMIT);
                Appointment updatedAppointment = appointmentRepository.getById(appointmentId, em);

                updatedAppointment.modifyAppointmentFields(updatedAppointmentForm.getDescription(),
                        updatedAppointmentForm.getRecordDate(),
                        updatedAppointmentForm.getDoctorName(),
                        updatedAppointmentForm.getImplantBrand(),
                        updatedAppointmentForm.getStatus(),
                        updatedAppointmentForm.getScheduledDate());

                appointmentRepository.update(updatedAppointment, em);
                return null;
            });


        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (RuntimeException re) {
            LOGGER.error("Failed to update an Appointment", re);
            throw new ServiceException("Randevu güncellenirken");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public List<AppointmentViewDTO> getAppointmentsForChosenRecordDate(LocalDate chosenRecordDate) {

        try {
            List<AppointmentViewDTO> appointments;

            appointments = txRunner.executeReadOnly( em ->
                            appointmentRepository.getAppointmentsForRecordDate(chosenRecordDate,em)
                    .stream().map( appointment -> new AppointmentViewDTO(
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
                    .toList()
            );
            return appointments;

        } catch (RuntimeException re) {
            LOGGER.error("Failed to get appointments for chosen record date", re);
            throw new ServiceException("Seçili gün için randevular yüklenirken");
        }
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public List<AppointmentViewDTO> getAppointmentsForPatient(long citizenNumber, boolean status) {
        try{
            List<AppointmentViewDTO> appointments;
            appointments =  txRunner.executeReadOnly( em->  appointmentRepository.getAppointmentsForPatient(citizenNumber,status,em)
                    .stream().map( appointment -> new AppointmentViewDTO(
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
                    .toList()
            );

            return appointments;
        }catch (RuntimeException re) {
            LOGGER.error("Failed to get appointments for patient", re);
            throw new ServiceException("Hastaya ait randevular yüklenirken");
        }
    }



    /**
     * {@inheritDoc}
     */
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

        List<AppointmentViewDTO> notifiedAppointments;

        try {
            notifiedAppointments = txRunner.executeReadOnly( em->

                 appointmentRepository.getNotifiedAppointments(pageIndex, pageSize, em)
                .stream().map(appointment -> new AppointmentViewDTO(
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
                        .toList()
            );

            return notifiedAppointments;

        }catch(RuntimeException re){
            LOGGER.error("Failed to get notified appointments", re);
            throw new ServiceException("Bitmiş randevular yüklenirken");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public HashSet<Integer> getRegisteredDaysOfTheMonthAsInteger(YearMonth yearMonth) {

        if(yearMonth == null) {
            LOGGER.warn("yearMonth parameter is null while getting the registered appointments of the month");
            throw new IllegalArgumentException("Tarih bilgisi boş olamaz.");
        }
        LocalDate firstDayOfMonth = yearMonth.atDay(1);
        LocalDate lastDayOfMonth = yearMonth.atDay(yearMonth.lengthOfMonth());


        try {
            return txRunner.executeReadOnly( em -> {

                List<LocalDate> registeredDaysOfTheMonth = appointmentRepository.getRegisteredDaysOfTheMonth(firstDayOfMonth, lastDayOfMonth, em);

                return registeredDaysOfTheMonth.stream()
                        .map(LocalDate::getDayOfMonth).collect(Collectors.toCollection(HashSet::new));

            });

        } catch (RuntimeException re) {
            LOGGER.error("Failed to get registered appointments of the month as integer", re);
            throw new ServiceException("Seçili ay için kayıtlı günler yüklenirken");
        }

    }



    /**
     * {@inheritDoc}
     */
    @Override
    public AppointmentReminderSummaryDTO getReminderSummary(int daysLookAhead) {

        LocalDate today = LocalDate.now();

        try {

            return txRunner.executeReadOnly( em -> {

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
                                ,appt.calculateRemainingForScheduleDate(today));
                        alarmedAppointments.add(alarmedDTO);
                    } else {
                        UpcomingAppointmentDTO upcomingAppointmentDTO = new UpcomingAppointmentDTO(appt.getId(),
                                appt.getRecordDate(),
                                appt.getPatient().getFullName(),
                                appt.calculateRemainingForScheduleDate(today));
                        upcomingAppointments.add(upcomingAppointmentDTO);
                    }
                }

                return new AppointmentReminderSummaryDTO(alarmedAppointments,upcomingAppointments);
            });



        } catch (RuntimeException re) {
            LOGGER.error("Failed to get reminder summary", re);
            throw new ServiceException("Yaklaşan ve alarmlı  randevular yüklenirken");
        }
    }



    /**
     * {@inheritDoc}
     */
    @Override
    public int getOverlapCountOnScheduledDate(LocalDate scheduledDate, String doctorName) {

        try {
            return txRunner.executeReadOnly( em ->
                    (int)appointmentRepository.getOverlapCount(scheduledDate,doctorName,em));

        }catch (RuntimeException re) {
            LOGGER.error("Failed to count overlaps for an appointment", re);
            throw new ServiceException("Randevu çakışması kontrol edilirken");
        }
    }



    /**
     * {@inheritDoc}
     */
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



    /**
     * {@inheritDoc}
     */
    @Override
    public AppointmentViewDTO getAppointmentDetails(int appointmentId) {
        try {
            return txRunner.executeReadOnly( em -> {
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
            });

        }catch (RuntimeException re) {
            LOGGER.error("Failed to get appointment details", re);
            throw new ServiceException("Randevu bilgisi yüklenirken");
        }
    }


}
