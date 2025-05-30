package com.avalansheee.patient_reminder_logger;

import java.time.LocalDate;
import java.util.List;

public class AppointmentServiceImpl implements AppointmentService{

    private final AppointmentRepository repo;
    private Appointment appointment;

    AppointmentServiceImpl(AppointmentRepository repo) {
        this.repo = repo;
    }

    @Override
    public String addAppt(Appointment appointment) {
        String errorMessage = validateAppointment(appointment);

        if (errorMessage.isEmpty()) {
            boolean success;
            if (appointment.getStatusCheck()) {
                success = repo.addAppt(appointment, "doneappointments");
            } else {
                success = repo.addAppt(appointment, "appointments");
            }

            if (!success) {
                return "DataBase Hatası...";
            }
        }

        return errorMessage;
    }



    @Override
    public boolean deleteAppt(Appointment appointment,String tableName) {
        Integer apptID = appointment.getApptID();
        return repo.deleteAppt(apptID, tableName);
    }



    @Override
    public String updateAppt(Appointment appointment) {

        String errorMessage = validateAppointment(appointment);

        if (!errorMessage.isEmpty()) return errorMessage;

        boolean success;

        if( this.appointment.getStatusCheck() ^ appointment.getStatusCheck() ) {  // Compares if statusCheck has changed on UpdatePage with XOR.

            if (appointment.getStatusCheck()) {  // If statusCheck is true after update, it is first updated,then moved to the doneappointments table.

                success = (repo.updateAppt(appointment,"appointments")) && switchTables(appointment, "appointments", "doneappointments");

            } else { // If statusCheck is false after update, it is first updated, then  moved to the appointments table.

                success = (repo.updateAppt(appointment,"doneappointments")) && switchTables(appointment, "doneappointments", "appointments");
            }
        } else{ // statusCheck hasn't changed. The appointment will just be updated in its own table.

            if (appointment.getStatusCheck()) {

                success = repo.updateAppt(appointment, "doneappointments");

            } else {

                success = repo.updateAppt(appointment,"appointments");

            }
        }



        if(!success) return "Database hatası...";

        return "";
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
    public List<Appointment> getAlarmedAppts() {

        return repo.getAlarmedAppts();
    }


    @Override
    public int countTotalAppts(String tableName) {
        return repo.countTotalAppts(tableName);
    }




    @Override
    public String validateAppointment(Appointment appointment) {


        if ((appointment.getPhoneNumber().toString().isEmpty()) || !(appointment.getPhoneNumber().toString().matches("\\d{10}"))) {
            return "Eksik bilgi girildi. Lütfen telefon numarasını 10 haneli giriniz";
        }

        if ((appointment.getTcNumber().toString().isEmpty()) || !(appointment.getTcNumber().toString().matches("\\d{11}"))) {
            return "Eksik bilgi girildi. Lütfen TC numarasını 11 haneli giriniz";
        }

        if (appointment.getPatientNameSurname().isEmpty() || appointment.getApptDescription().isEmpty() ||
                appointment.getRecordDate() == null || appointment.getPatientBirthDate().isEmpty() ||
                appointment.getDoctorName() == null || appointment.getImplantBrand() == null) {
            return "Eksik bilgi girildi. Lütfen tüm alanları doldurunuz.";
        }

        return "";
    }


    @Override
    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    @Override
    public Appointment getAppointment() {
        return appointment;
    }


}





















