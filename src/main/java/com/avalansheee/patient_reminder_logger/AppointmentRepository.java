package com.avalansheee.patient_reminder_logger;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository {

    boolean addAppt(Appointment appointment, String tableName);

    List<Appointment> searchAppts(String searchBarInput, String tableName);

    boolean deleteAppt(Integer apptID, String tableName);

    boolean updateAppt(Appointment appointment, String tableName);

    List<Appointment> getDoneAppts();

    List<Appointment> getApptsForDate(LocalDate date);

    boolean hasApptsOnDate(LocalDate date);

    List<Appointment> getClosestFiveAppts();

    List<Appointment> getAlarmedAppts();

    boolean switchTables(Appointment appointment, String fromTable, String toTable);

    int countTotalAppts(String tableName);
}
