package com.avalansheee.patient_reminder_logger.model.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String description;

    @Column(name ="record_date",nullable = false)
    private LocalDate recordDate;

    @Column(name = "doctor_name", nullable = false)
    private String doctorName;

    @Column(name = "implant_brand",nullable = false)
    private String implantBrand;

    @Column(nullable = false)
    private Boolean status;

    @Column(name = "scheduled_date",nullable = false)
    private LocalDate scheduledDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    public Appointment(String description, LocalDate recordDate, String doctorName, String implantBrand, Boolean status, LocalDate scheduledDate, Patient patient) {
        modifyAppointmentFields(description,recordDate,doctorName,implantBrand,status,scheduledDate);
        this.patient = patient;
    }



    private String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Açıklama boş bırakılamaz.");
        }
        if(description.length() > 255) {
            throw new IllegalArgumentException("Açıklama 255 karakterden fazla olmamaz.");
        }
        return description;
    }

    private LocalDate validateRecordDate(LocalDate recordDate) {
        if (recordDate == null) {
            throw new IllegalArgumentException("Randevu tarihi seçilmedi.");
        }
        if(this.status == true && recordDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Henüz kayıt tarihine ulaşılmamış bir randevu için, 'Randevu Bilgisi Verildi' işaretlenemez.");
        }
        return recordDate;
    }

    private String validateDoctorName(String doctorName) {
        if (doctorName == null || doctorName.isBlank()) {
            throw new IllegalArgumentException("Doktor adı seçilmedi.");
        }
        if(doctorName.length() > 50) {
            throw new IllegalArgumentException("Doktor adı 50 karakterden fazla olamaz.");
        }
        return doctorName;
    }

    private String validateImplantBrand(String implantBrand) {
        if (implantBrand == null || implantBrand.isBlank()) {
            throw new IllegalArgumentException("İmplant markası seçilmedi.");
        }
        if(implantBrand.length() > 50) {
            throw new IllegalArgumentException("İmplant markası 50 karakterden fazla olamaz.");
        }
        return implantBrand;
    }

    private LocalDate validateScheduledDate(LocalDate scheduledDate) {

        if (scheduledDate == null) {
            throw new IllegalArgumentException("Planlanan tarih boş bırakılamaz !");
        }

        if( !(scheduledDate.isAfter(this.recordDate)) && this.status == false ) {
            throw new IllegalArgumentException("Alarmlı randevular için; planladığınız tarih, randevu eklenme tarihinden sonra olmalıdır!");
        }

        if(scheduledDate.isAfter(LocalDate.now()) && status == true) {
            throw new IllegalArgumentException("Planlanan tarihi henüz gelmeyen randevu için 'Randevu Bilgisi Verildi' işaretlenemez! ");
        }

        return scheduledDate;
    }

    private boolean validateStatus(Boolean status) {
        if (status == null) {
            throw new IllegalArgumentException("Randevu bilgisi boş bırakılamaz!");
        }
        return status;
    }

    public void modifyAppointmentFields(String description, LocalDate recordDate, String doctorName, String implantBrand, Boolean status,LocalDate scheduledDate) {
        this.status = validateStatus(status);
        this.description = validateDescription(description);
        this.recordDate = validateRecordDate(recordDate);
        this.doctorName = validateDoctorName(doctorName);
        this.implantBrand = validateImplantBrand(implantBrand);
        this.scheduledDate = validateScheduledDate(scheduledDate);
    }

    public Long calculateRemainingForScheduleDate() {
        return ChronoUnit.DAYS.between(LocalDate.now(), this.scheduledDate);
    }



}

