package com.avalansheee.patient_reminder_logger.repository.appointment;

import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;

public interface IAppointmentRepository {


    Appointment getById(int id, EntityManager em);
    void save(Appointment appointment, EntityManager em);
    void delete(Integer appointmentId, EntityManager em);
    Long countByStatus(Boolean status , EntityManager em);
    void update(Appointment updatedAppointment, EntityManager em);
    List<Appointment> getAppointmentsForRecordDate(LocalDate date , EntityManager em);
    List<Appointment> getAppointmentsForPatient(Long citizenNumber, boolean status, EntityManager em);
    List<LocalDate> getRegisteredDaysOfTheMonth(LocalDate firstDay,LocalDate lastDay, EntityManager em);
    List<Appointment> getNotifiedAppointments(int pageIndex, int pageSize, EntityManager em);
    List<Appointment> getPendingAppointmentsUpTo(LocalDate targetDate, EntityManager em);
    Long getOverlapCount(LocalDate scheduledDate, String doctorName, EntityManager em);






}
