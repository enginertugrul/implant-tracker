package com.avalansheee.patient_reminder_logger;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    String addAppt(Appointment appointment);

    boolean deleteAppt(Appointment appointment,String tableName);

    String updateAppt(Appointment appointment);

    boolean switchTables(Appointment appointment, String fromTable, String toTable);

    List<Appointment> searchAppointments(String query, String tableName);

    boolean hasApptsOnDate(LocalDate date);

    List<Appointment> getApptsForDate(LocalDate date);

    List<Appointment> getClosestFiveAppts();

    List<Appointment> getDoneAppts();

    List<Appointment> getAlarmedAppts();

    int countTotalAppts(String tableName);

    String validateAppointment(Appointment appointment);

    void setAppointment(Appointment appointment);

    Appointment getAppointment();




}
