package com.avalansheee.patient_reminder_logger.service.appointment;

import com.avalansheee.patient_reminder_logger.model.dto.appointment.*;
import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;


public interface IAppointmentService {

    void createAppointment(AppointmentFormDTO appointmentFormDTO, Patient patient);
    void deleteAppointment(Integer appointmentId);
    void updateAppointment(Appointment updatedAppointment);
    Long getNumberOfAppointments(Boolean status);
    List<AppointmentViewDTO> getAppointmentsForChosenDate(LocalDate chosenDate);
    List<AppointmentViewDTO> getAppointmentsForPatient(int id,boolean status);
    HashSet<Integer> getRegisteredDaysOfTheMonthAsInteger(YearMonth yearMonth);

    List<AppointmentViewDTO> getNotifiedAppointments(int pageIndex, int pageSize);

    DailyCheckedAppointmentDTO getDailyAppointments();

    AppointmentOverlapInfo getNumberOfOverlaps(LocalDate recordDate, String daysAfter, String doctorName);







}
