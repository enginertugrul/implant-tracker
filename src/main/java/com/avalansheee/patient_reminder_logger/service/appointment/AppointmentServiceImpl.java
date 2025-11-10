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



import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;



public class AppointmentServiceImpl implements IAppointmentService {

    private final EntityManagerFactory emf;
    private final IAppointmentRepository appointmentRepository;

    public AppointmentServiceImpl(EntityManagerFactory emf, IAppointmentRepository appointmentRepository) {
        this.emf = emf;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public void createAppointment(AppointmentFormDTO appointmentFormDTO, int patientId) {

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
        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (Exception e) {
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

        } catch (Exception e) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Randevu silinirken");
        }
    }

    @Override
    public Long getNumberOfAppointments(Boolean status) {
        try (EntityManager em = emf.createEntityManager()) {
            return appointmentRepository.count(status,em);
        } catch (Exception e) {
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
        } catch (Exception e) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Randevu güncellenirken");
        }

    }

    @Override
    public List<AppointmentViewDTO> getAppointmentsForChosenDate(LocalDate chosenDate) {

        try (EntityManager em = emf.createEntityManager()) {
            List<Appointment> appointments = appointmentRepository.getAppointmentsForDate(chosenDate,em);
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
        } catch (Exception e) {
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
        }catch (Exception e) {
            throw new ServiceException("Hastaya ait randevular yüklenirken");
        }
    }

    @Override
    public List<AppointmentViewDTO> getNotifiedAppointments(int pageIndex, int pageSize) {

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
        }catch(Exception e){
            throw new ServiceException("Bitmiş randevular yüklenirken");
        }

    }

    @Override
    public HashSet<Integer> getRegisteredDaysOfTheMonthAsInteger(YearMonth yearMonth) {

        if(yearMonth == null) {
            throw new IllegalArgumentException("Tarih bilgisi boş olamaz.");
        }
        LocalDate firstDayOfMonth = yearMonth.atDay(1);
        LocalDate lastDayOfMonth = yearMonth.atDay(yearMonth.lengthOfMonth());


        try (EntityManager em = emf.createEntityManager()) {
            List<LocalDate> registeredDaysOfTheMonth = appointmentRepository.getRegisteredDaysOfTheMonth(firstDayOfMonth, lastDayOfMonth, em);
            return registeredDaysOfTheMonth.stream()
                    .map(LocalDate::getDayOfMonth).collect(Collectors.toCollection(HashSet::new));
        } catch (Exception e) {
            throw new ServiceException("Seçili ay için kayıtlı günler yüklenirken");
        }

    }



    @Override
    public DailyCheckedAppointmentDTO getDailyAppointments() {

        try (EntityManager em = emf.createEntityManager()){

            List<Appointment> dailyAppointments =  appointmentRepository.getDailyAppointments(LocalDate.now().plusDays(10),em);
            List<AlarmedAppointmentDTO> alarmedAppointments = new ArrayList<>();
            List<UpcomingAppointmentDTO> upcomingAppointments = new ArrayList<>();

            for (Appointment a : dailyAppointments) {
                if (a.getScheduledDate().isBefore(LocalDate.now()) || a.getScheduledDate().isEqual(LocalDate.now())) {
                    AlarmedAppointmentDTO alarmedDTO = new AlarmedAppointmentDTO(a.getId(),
                            a.getRecordDate(),
                            a.getPatient().getFullName()
                            , a.getDescription()
                            , a.getPatient().getPhoneNumber()
                            ,a.calculateRemainingForScheduleDate());
                    alarmedAppointments.add(alarmedDTO);
                } else {
                    UpcomingAppointmentDTO upcomingAppointmentDTO = new UpcomingAppointmentDTO(a.getId(),
                            a.getRecordDate(),
                            a.getPatient().getFullName(),
                            a.calculateRemainingForScheduleDate());
                    upcomingAppointments.add(upcomingAppointmentDTO);
                }
            }

            return new DailyCheckedAppointmentDTO(alarmedAppointments,upcomingAppointments);

        } catch (Exception e) {
            throw new ServiceException("Günlük randevular kontrol edilirken");
        }
    }

    @Override
    public AppointmentOverlapInfo getOverlapOnScheduledDate(LocalDate scheduledDate, String doctorName) {

        try (EntityManager em = emf.createEntityManager()) {
            int overlapCount = appointmentRepository.isOverlapped(scheduledDate,doctorName,em).intValue();
            if (overlapCount > 0) {
                return new AppointmentOverlapInfo(scheduledDate,overlapCount);
            }

            return null;
        }catch (Exception e) {
            throw new ServiceException("Hasta çakışması kontrol edilirken");
        }
    }


    @Override
    public LocalDate calculateScheduledDate(LocalDate prevRecordDate, LocalDate recordDate, LocalDate prevScheduledDate, String daysToAddString) {

        if (prevRecordDate == null) {
            prevRecordDate = recordDate;
        }

        int daysToAdd;
        try {
            daysToAdd = Integer.parseInt(daysToAddString);
        }catch (NumberFormatException e) {
            throw new IllegalArgumentException("Eklenecek gün için rakam girmelisiniz.");
        }

        int recordDateDiff = (int) ChronoUnit.DAYS.between(prevRecordDate, recordDate); // going to be 0 if recordDate hasn't changed.


        if (prevScheduledDate == null) {  // for insertion, daysToAdd is going to added immediately to recordDate, that is going to form
            return recordDate.plusDays(daysToAdd);

        } else { // for alteration;
            return prevRecordDate.plusDays(ChronoUnit.DAYS.between(prevRecordDate,prevScheduledDate)) // respecting appointment's previous recordDate and scheduledDate difference
                    .plusDays(daysToAdd) // daysToAdd input of alteration
                    .plusDays(recordDateDiff); // respecting the difference between recordDate and scheduledDate when recordDate modified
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
        }catch (Exception e) {
            throw new ServiceException("Randevu bilgisi yüklenirken");
        }
    }

    @Override
    public boolean isHoliday(LocalDate date) {
        // will be implemented later
        return false;
    }
}
