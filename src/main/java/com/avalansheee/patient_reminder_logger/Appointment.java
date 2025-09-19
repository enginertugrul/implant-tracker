package com.avalansheee.patient_reminder_logger;

import java.time.LocalDate;

public class Appointment {

    private Integer apptID;
    private LocalDate recordDate;
    private String patientNameSurname;
    private String apptDescription;

    private String patientBirthDate;
    private Long phoneNumber;
    private Long tcNumber;
    private String doctorName;
    private String implantBrand;
    private Boolean statusCheck;
    private LocalDate scheduledDate;
    private Integer daysLeft;


//    public Appointment(LocalDate recordDate, String patientNameSurname, String apptDescription , String patientBirthDate, Long phoneNumber, Long tcNumber,
//                       String doctorName, String implantBrand, boolean statusCheck, LocalDate scheduledDate, Integer apptID) {
//
//        this.recordDate = recordDate;
//        this.patientNameSurname = patientNameSurname;
//        this.apptDescription = apptDescription;
//        this.patientBirthDate = patientBirthDate;
//        this.phoneNumber = phoneNumber;
//        this.tcNumber = tcNumber;
//        this.doctorName = doctorName;
//        this.implantBrand = implantBrand;
//        this.statusCheck = statusCheck;
//        this.scheduledDate = scheduledDate;
//        this.apptID = apptID;
//    }


//    public Appointment(LocalDate recordDate, String patientNameSurname, String apptDescription , String patientBirthDate, Long phoneNumber, Long tcNumber,
//                       String doctorName, String implantBrand, boolean statusCheck, LocalDate scheduledDate) {
//
//        this.recordDate = recordDate;
//        this.patientNameSurname = patientNameSurname;
//        this.apptDescription = apptDescription;
//        this.patientBirthDate = patientBirthDate;
//        this.phoneNumber = phoneNumber;
//        this.tcNumber = tcNumber;
//        this.doctorName = doctorName;
//        this.implantBrand = implantBrand;
//        this.statusCheck = statusCheck;
//        this.scheduledDate = scheduledDate;
//    }




    public Appointment(String patientNameSurname, String apptDescription, Long phoneNumber, Integer daysLeft) {

        this.patientNameSurname = patientNameSurname;
        this.apptDescription = apptDescription;
        this.phoneNumber = phoneNumber;
        this.daysLeft = daysLeft;

    }

    public Appointment(LocalDate recordDate, String patientNameSurname, String apptDescription, Long phoneNumber, Integer daysLeft) {

        this.recordDate = recordDate;
        this.patientNameSurname = patientNameSurname;
        this.apptDescription = apptDescription;
        this.phoneNumber = phoneNumber;
        this.daysLeft = daysLeft;

    }








    public LocalDate getRecordDate() {
        return recordDate;
    }
    public String getPatientNameSurname() {
        return patientNameSurname;
    }
    public String getApptDescription() {
        return apptDescription;
    }
    public String getPatientBirthDate() {
        return patientBirthDate;
    }
    public Long getPhoneNumber() {
        return phoneNumber;
    }
    public Long getTcNumber() {
        return tcNumber;
    }
    public String getDoctorName() {
        return doctorName;
    }
    public String getImplantBrand() {
        return implantBrand;
    }
    public boolean getStatusCheck() {
        return statusCheck;
    }
    public LocalDate getScheduledDate() { return scheduledDate;}
    public Integer getDaysLeft() {return daysLeft;}
    public Integer getApptID() {return apptID;}





    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;}




}
