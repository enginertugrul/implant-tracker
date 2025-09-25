package com.avalansheee.patient_reminder_logger.service.appointment;

import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.*;
import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.repository.appointment.IAppointmentRepository;
import com.avalansheee.patient_reminder_logger.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;


import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

public class AppointmentServiceImpl implements IAppointmentService {

    private final EntityManagerFactory emf;
    private final IAppointmentRepository appointmentRepository;

    public AppointmentServiceImpl(EntityManagerFactory emf, IAppointmentRepository appointmentRepository) {
        this.emf = emf;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public void createAppointment(AppointmentFormDTO appointmentFormDTO, Patient patient) {


        Appointment appointment = new Appointment(
                appointmentFormDTO.getDescription(),
                appointmentFormDTO.getRecordDate(),
                appointmentFormDTO.getDoctorName(),
                appointmentFormDTO.getImplantBrand(),
                appointmentFormDTO.getStatus(),
                appointmentFormDTO.getDaysAfter(),
                patient
        );

        EntityTransaction tx = null;

        try (EntityManager em = emf.createEntityManager()){
            tx = em.getTransaction();
            tx.begin();

            appointmentRepository.save(appointment,em);
            tx.commit();
        } catch(Exception e) {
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
    public void updateAppointment(Appointment updatedAppointment) {

        EntityTransaction tx = null;
        try(EntityManager em = emf.createEntityManager()){
            tx = em.getTransaction();
            tx.begin();
            appointmentRepository.update(updatedAppointment,em);
            tx.commit();

        }catch(Exception e) {
            JPAUtil.rollBackTransaction(tx);
            throw new ServiceException("Randevu güncellenirken");
        }

    }

    @Override
    public List<AppointmentViewDTO> getAppointmentsForChosenDate(LocalDate chosenDate) {

        try (EntityManager em = emf.createEntityManager()) {
            List<Appointment> rawAppointments = appointmentRepository.getAppointmentsForDate(chosenDate,em);
            return rawAppointments.stream().map( raw -> new AppointmentViewDTO(raw.getId(),
                    raw.getDescription(),
                    raw.getRecordDate(),
                    raw.getDoctorName(),
                    raw.getImplantBrand(),
                    raw.getScheduledDate(),
                    raw.getPatient().getId(),
                    raw.getPatient().getFullName(),
                    raw.getPatient().getPhoneNumber(),
                    raw.getPatient().getCitizenNumber())
            ).toList();
        } catch (Exception e) {
            throw new ServiceException("Seçili gün için randevular yüklenirken");
        }
    }

    @Override
    public List<AppointmentViewDTO> getAppointmentsForPatient(int patientId, boolean status) {
        try(EntityManager em = emf.createEntityManager()){
            List<Appointment> appointmentList = appointmentRepository.getAppointmentsForPatient(patientId,status,em);
            return appointmentList.stream().map( raw -> new AppointmentViewDTO(raw.getId(),
                    raw.getDescription(),
                    raw.getRecordDate(),
                    raw.getDoctorName(),
                    raw.getImplantBrand(),
                    raw.getScheduledDate(),
                    raw.getPatient().getId(),
                    raw.getPatient().getFullName(),
                    raw.getPatient().getPhoneNumber(),
                    raw.getPatient().getCitizenNumber())
            ).collect(toList());
        }catch (Exception e) {
            throw new ServiceException("Hastaya ait randevular yüklenirken");
        }
    }

    @Override
    public List<AppointmentViewDTO> getNotifiedAppointments(int pageIndex, int pageSize) {

        List<Appointment> notifiedAppointments;

        try(EntityManager em = emf.createEntityManager()) {
            notifiedAppointments = appointmentRepository.getNotifiedAppointments(pageIndex, pageSize, em);
            return notifiedAppointments.stream().map(appointment -> new AppointmentViewDTO(appointment.getId(),
                     appointment.getDescription(),
                     appointment.getRecordDate(),
                     appointment.getDoctorName(),
                     appointment.getImplantBrand(),
                     appointment.getScheduledDate(),
                     appointment.getPatient().getId(),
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
                    AlarmedAppointmentDTO alarmedDTO = new AlarmedAppointmentDTO(a.getRecordDate(),
                            a.getPatient().getFullName()
                            , a.getDescription()
                            , a.getPatient().getPhoneNumber()
                            ,a.calculateRemainingForScheduleDate());
                    alarmedAppointments.add(alarmedDTO);
                } else {
                    UpcomingAppointmentDTO upcomingAppointmentDTO = new UpcomingAppointmentDTO(a.getRecordDate(),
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
    public AppointmentOverlapInfo getNumberOfOverlaps(LocalDate recordDate, String daysAfter, String doctorName) {
        int daysAfterInteger = Integer.parseInt(daysAfter);
        LocalDate scheduledDate = recordDate.plusDays(daysAfterInteger);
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
}
