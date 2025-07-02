package com.avalansheee.patient_reminder_logger.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long appointmentId;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDate recordDate;

    @Column(nullable = false)
    private String doctorName;

    @Column(nullable = false)
    private String implantBrand;

    private Boolean appointmentStatus;

    private LocalDate scheduledDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "citizen_id", nullable = false)
    private Patient patient;



    public Long getAppointmentId() {
        return appointmentId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getImplantBrand() {
        return implantBrand;
    }

    public Boolean getAppointmentStatus() {
        return appointmentStatus;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public Patient getPatient() {
        return patient;
    }
}

