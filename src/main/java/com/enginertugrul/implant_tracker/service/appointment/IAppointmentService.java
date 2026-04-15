package com.enginertugrul.implant_tracker.service.appointment;

import com.enginertugrul.implant_tracker.model.dto.appointment.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;


public interface IAppointmentService {


    int createAppointment(AppointmentFormDTO appointmentFormDTO, int patientId);
    void deleteAppointment(Integer appointmentId);
    void updateAppointment(AppointmentFormDTO updatedAppointmentForm,int appointmentId);
    Long getNumberOfAppointmentsByStatus(Boolean status);
    List<AppointmentViewDTO> getAppointmentsForChosenRecordDate(LocalDate chosenDate);
    List<AppointmentViewDTO> getAppointmentsForPatient(Long citizenNumber,boolean status);
    HashSet<Integer> getRegisteredDaysOfTheMonthAsInteger(YearMonth yearMonth);
    List<AppointmentViewDTO> getNotifiedAppointments(int pageIndex, int pageSize);
    AppointmentReminderSummaryDTO getReminderSummary(int daysLookAhead);
    int getOverlapCountOnScheduledDate(LocalDate scheduledDate, String doctorName);
    LocalDate calculateScheduledDate(LocalDate prevRecordDate, LocalDate recordDate, LocalDate prevScheduledDate, String daysToAdd);
    AppointmentViewDTO getAppointmentDetails(int appointmentId);










}
