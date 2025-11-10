package com.avalansheee.patient_reminder_logger.model.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.util.List;


@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "citizen_number",nullable = false , unique = true)
    private Long citizenNumber;

    @Column(name = "full_name",nullable = false)
    private String fullName;

    @Column(name = "phone_number", nullable = false)
    private Long phoneNumber;

    @OneToMany (mappedBy = "patient",cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Appointment> appointments;

    public Patient(String citizenNumber, String fullName, String phoneNumber) {
        changePatientInfo(citizenNumber, fullName, phoneNumber);
    }

    public void changePatientInfo(String citizenNumber, String fullName, String phoneNumber){
        this.fullName = validateFullName(fullName);
        this.citizenNumber = validateCitizenNumber(citizenNumber);
        this.phoneNumber = validatePhoneNumber(phoneNumber);
    }


    private Long validateCitizenNumber(String citizenNumber) {
        if(!citizenNumber.matches("\\d{11}")) {
            throw new IllegalArgumentException("Geçersiz TC kimlik numarası. TC kimlik numarası 11 haneli olmalıdır.");
        }
        return Long.parseLong(citizenNumber);
    }

    private String validateFullName(String fullName) {
        if(fullName == null || fullName.trim().isBlank()) {
            throw new IllegalArgumentException("İsim boş bırakılamaz!");
        }
        if (fullName.length() > 60) {
            throw new IllegalArgumentException("Tam isim 60 karakterden uzun olamaz!");
        }

        if (fullName.length() < 3 ) {
            throw new IllegalArgumentException("Hasta tam ismi 2 karakterden fazla olmalıdır!");
        }

        return fullName;

    }

    private Long validatePhoneNumber(String phoneNumber) {
        if (!phoneNumber.matches("\\d{10}")) {
            throw new IllegalArgumentException("Geçersiz telefon numarası. Telefon numarası 10 haneli olmalıdır.");
        }
        return Long.parseLong(phoneNumber);
    }


}
