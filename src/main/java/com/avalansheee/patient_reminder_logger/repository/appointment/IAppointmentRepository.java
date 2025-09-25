package com.avalansheee.patient_reminder_logger.repository.appointment;

import com.avalansheee.patient_reminder_logger.model.dto.appointment.AlarmedAppointmentDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;

public interface IAppointmentRepository {



    void save(Appointment appointment, EntityManager em);
    void delete(Integer appointmentId, EntityManager em);
    Long count(Boolean status , EntityManager em);
    void update(Appointment updatedAppointment, EntityManager em);
    List<Appointment> getAppointmentsForDate(LocalDate date , EntityManager em);
    List<Appointment> getAppointmentsForPatient(int patientId, boolean status, EntityManager em);
    List<LocalDate> getRegisteredDaysOfTheMonth(LocalDate firstDay,LocalDate lastDay, EntityManager em);
    List<Appointment> getNotifiedAppointments(int pageIndex, int pageSize, EntityManager em);
    List<Appointment> getDailyAppointments(LocalDate targetDate, EntityManager em);
    Long isOverlapped(LocalDate scheduledDate, String doctorName, EntityManager em);






}
