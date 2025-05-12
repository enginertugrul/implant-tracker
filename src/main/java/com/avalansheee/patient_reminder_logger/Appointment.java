package com.avalansheee.patient_reminder_logger;


import javafx.beans.property.*;

import java.time.LocalDate;

public class Appointment {

    private IntegerProperty apptID;
    private  ObjectProperty<LocalDate> recordDate;
    private  StringProperty patientNameSurname;
    private  StringProperty apptDescription;

    private StringProperty patientBirthDate;
    private LongProperty phoneNumber;
    private LongProperty tcNumber;
    private StringProperty doctorName;
    private StringProperty implantBrand;
    private BooleanProperty statusCheck;
    private ObjectProperty<LocalDate> scheduledDate;
    private IntegerProperty daysLeft;


    public Appointment(LocalDate recordDate, String patientNameSurname, String apptDescription , String patientBirthDate, Long phoneNumber, Long tcNumber,
                       String doctorName, String implantBrand, boolean statusCheck, LocalDate scheduledDate, Integer apptID) {

        this.recordDate = new SimpleObjectProperty<>(recordDate);
        this.patientNameSurname = new SimpleStringProperty(patientNameSurname);
        this.apptDescription = new SimpleStringProperty(apptDescription);
        this.patientBirthDate = new SimpleStringProperty(patientBirthDate);
        this.phoneNumber = new SimpleLongProperty(phoneNumber);
        this.tcNumber = new SimpleLongProperty(tcNumber);
        this.doctorName = new SimpleStringProperty(doctorName);
        this.implantBrand = new SimpleStringProperty(implantBrand);
        this.statusCheck = new SimpleBooleanProperty(statusCheck);
        this.scheduledDate = new SimpleObjectProperty<>(scheduledDate);
        this.apptID = new SimpleIntegerProperty(apptID);
    }


    public Appointment(LocalDate recordDate, String patientNameSurname, String apptDescription , String patientBirthDate, Long phoneNumber, Long tcNumber,
                       String doctorName, String implantBrand, boolean statusCheck, LocalDate scheduledDate) {

        this.recordDate = new SimpleObjectProperty<>(recordDate);
        this.patientNameSurname = new SimpleStringProperty(patientNameSurname);
        this.apptDescription = new SimpleStringProperty(apptDescription);
        this.patientBirthDate = new SimpleStringProperty(patientBirthDate);
        this.phoneNumber = new SimpleLongProperty(phoneNumber);
        this.tcNumber = new SimpleLongProperty(tcNumber);
        this.doctorName = new SimpleStringProperty(doctorName);
        this.implantBrand = new SimpleStringProperty(implantBrand);
        this.statusCheck = new SimpleBooleanProperty(statusCheck);
        this.scheduledDate = new SimpleObjectProperty<>(scheduledDate);
    }




    public Appointment(String patientNameSurname, String apptDescription, Long phoneNumber, Integer daysLeft) {

        this.patientNameSurname = new SimpleStringProperty(patientNameSurname);
        this.apptDescription = new SimpleStringProperty(apptDescription);
        this.phoneNumber = new SimpleLongProperty(phoneNumber);
        this.daysLeft = new SimpleIntegerProperty(daysLeft);

    }

    public Appointment(LocalDate recordDate, String patientNameSurname, String apptDescription, Long phoneNumber, Integer daysLeft) {

        this.recordDate = new SimpleObjectProperty<>(recordDate);
        this.patientNameSurname = new SimpleStringProperty(patientNameSurname);
        this.apptDescription = new SimpleStringProperty(apptDescription);
        this.phoneNumber = new SimpleLongProperty(phoneNumber);
        this.daysLeft = new SimpleIntegerProperty(daysLeft);

    }









    public ObjectProperty<LocalDate> recordDateProperty() {
        return recordDate;
    }
    public StringProperty patientNameSurnameProperty() {
        return patientNameSurname;
    }
    public StringProperty apptDescriptionProperty() {
        return apptDescription;
    }
    public StringProperty patientBirthDateProperty() {
        return patientBirthDate;
    }
    public LongProperty phoneNumberProperty() {
        return phoneNumber;
    }
    public LongProperty tcNumberProperty() {
        return tcNumber;
    }
    public StringProperty doctorNameProperty() {
        return doctorName;
    }
    public StringProperty implantBrandProperty() {
        return implantBrand;
    }
    public BooleanProperty statusCheckProperty() {
        return statusCheck;
    }
    public ObjectProperty<LocalDate> scheduledDateProperty() {
        return scheduledDate;
    }
    public IntegerProperty daysLeftProperty() {return daysLeft; }
    public IntegerProperty idProperty() {return apptID;}





    public LocalDate getRecordDate() {
        return recordDate.get();
    }
    public String getPatientNameSurname() {
        return patientNameSurname.get();
    }
    public String getApptDescription() {
        return apptDescription.get();
    }
    public String getPatientBirthDate() {
        return patientBirthDate.get();
    }
    public Long getPhoneNumber() {
        return phoneNumber.get();
    }
    public Long getTcNumber() {
        return tcNumber.get();
    }
    public String getDoctorName() {
        return doctorName.get();
    }
    public String getImplantBrand() {
        return implantBrand.get();
    }
    public boolean getStatusCheck() {
        return statusCheck.get();
    }
    public LocalDate getScheduledDate() { return scheduledDate.get();}
    public Integer getDaysLeft() {return daysLeft.get();}
    public Integer getApptID() {return apptID.get();}



    public void setStatusCheck(boolean statusCheckbool) {
        this.statusCheck.set(statusCheckbool);
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate.set(scheduledDate);}




}
