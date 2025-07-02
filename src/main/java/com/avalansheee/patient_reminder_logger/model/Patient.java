package com.avalansheee.patient_reminder_logger.model;


import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    private Long citizenId;

    private String name;

    private String surname;

    private Long phoneNo;

    @OneToMany (mappedBy = "patient",cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Appointment> appointments;

    public String getName() {
        return name;
    }

    public Long getCitizenId() {
        return citizenId;
    }

    public String getSurname() {
        return surname;
    }

    public Long getPhoneNo() {
        return phoneNo;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}
