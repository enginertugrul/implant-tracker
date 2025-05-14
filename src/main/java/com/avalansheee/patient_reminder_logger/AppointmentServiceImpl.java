package com.avalansheee.patient_reminder_logger;

import java.time.LocalDate;
import java.util.List;

public class AppointmentServiceImpl implements AppointmentService{

    private final AppointmentRepository repo;

    AppointmentServiceImpl(AppointmentRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean addAppt(Appointment appointment) {

        if (AppUtils.isValidInput(appointment)) {

            if (appointment.getStatusCheck()) {
                return repo.addAppt(appointment, "doneappointments");
            }

            return repo.addAppt(appointment, "appointments");
        }

        return false;
    }



    @Override
    public boolean deleteAppt(Appointment appointment,String tableName) {
        Integer apptID = appointment.getApptID();
        return repo.deleteAppt(apptID, tableName);
    }



    @Override
    public boolean updateAppt(Appointment appointment) {

    if(AppUtils.isValidInput(appointment)) {
        if (appointment.getStatusCheck()) {
            repo.updateAppt(appointment, "appointments");
            return repo.switchTables(appointment,"appointments","doneappointments");
        }
        return repo.updateAppt(appointment,"appointments");
    }

        return false;
    }



    @Override
    public boolean switchTables(Appointment appointment, String fromTable, String toTable) {

        return repo.switchTables(appointment,fromTable,toTable);
    }

    @Override
    public List<Appointment> searchAppointments(String query, String tableName) {
        return repo.searchAppts(query, tableName);
    }

    @Override
    public boolean hasApptsOnDate(LocalDate date) {
        return repo.hasApptsOnDate(date);
    }

    @Override
    public List<Appointment> getApptsForDate(LocalDate date) {
        return repo.getApptsForDate(date);
    }

    @Override
    public List<Appointment> getClosestFiveAppts() {
        return repo.getClosestFiveAppts();
    }

    @Override
    public List<Appointment> getDoneAppts() {
        return repo.getDoneAppts();
    }

    @Override
    public void alarmChecker() {

        List<Appointment> alarmedAppts = repo.getAlarmedAppts();

        if (!alarmedAppts.isEmpty()) {

            for (Appointment appt : alarmedAppts) {
                if (appt.getDaysLeft() == 0) {

                    Alert alert = new Alert(Alert.AlertType.WARNING, "Alarm", "Hastayı Bilgilendirmeniz Gerekli", "Lüfen" + " " + appt.getPatientNameSurname() + " adlı hastanın randevu bilgisini bugün veriniz" + "\n\n" + "Randevu Açıklaması: " + appt.getApptDescription() + "\n" + "Telefon Numarası: " + appt.getPhoneNumber());
                    AlertManager.popUpAlert(alert);


                } else {
                    Alert alert2 = new Alert(Alert.AlertType.WARNING, "Alarm", "Hastayı Bilgilendirmeniz Gerekli", appt.getPatientNameSurname() + " adlı hastanın randevu bilgisi " + -(appt.getDaysLeft()) + " gün önce verilmesi gerekiyordu. " + "\n\n" + "Randevu Açıklaması: " + appt.getApptDescription() + "\n" + "Telefon Numarası: " + appt.getPhoneNumber());
                    AlertManager.popUpAlert(alert2);
                }
            }
        }
    }


    @Override
    public int countTotalAppts(String tableName) {
        return repo.countTotalAppts(tableName);
    }











}





















