package com.enginertugrul.implant_tracker.model.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.util.List;




/**
 * JPA entity persisted to the {@code patients} database table, representing a single
 * dental-implant patient.
 *
 * <p>The citizen identification number and phone number are accepted as {@code String}
 * values for format validation and stored internally as {@code Long} after parsing. The
 * citizen number must be exactly 11 decimal digits; the phone number must be exactly 10
 * decimal digits.
 *
 * <p>The {@code appointments} association uses {@code CascadeType.ALL} and
 * {@code FetchType.LAZY}. All JPA lifecycle operations on a {@code Patient} propagate to
 * its {@link Appointment} collection, and the collection is not initialized unless
 * explicitly accessed within an active persistence context.
 *
 * <p>The no-argument constructor is {@code PROTECTED} and exists solely to satisfy the
 * JPA specification. Application code must use
 * {@link Patient#Patient(String, String, String)} to create valid instances.
 *
 * @see com.enginertugrul.implant_tracker.service.patient.PatientServiceImpl
 * @see com.enginertugrul.implant_tracker.repository.patient.PatientRepositoryImpl
 * @see Appointment
 *
 * @implNote The constructor delegates entirely to
 * {@link #modifyPatientFields(String, String, String)}, ensuring that the create path and
 * the update path apply identical validation constraints with no duplication.
 *
 */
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



    /**
     * Constructs a fully validated {@code Patient} by delegating to
     * {@link #modifyPatientFields(String, String, String)}.
     *
     * @param citizenNumber the Turkish national identity number of the patient; must consist
     *                      of exactly 11 decimal digits and must not be {@code null}.
     * @param fullName      the patient's full name; must not be {@code null}, must not be
     *                      blank, and must be between 3 and 60 characters inclusive.
     * @param phoneNumber   the patient's phone number; must consist of exactly 10 decimal
     *                      digits and must not be {@code null}.
     * @throws IllegalArgumentException if any parameter fails its validation constraint.
     */
    public Patient(String citizenNumber, String fullName, String phoneNumber) {
        modifyPatientFields(citizenNumber, fullName, phoneNumber);
    }




    /**
     * Validates and replaces the patient's citizen number, full name, and phone number.
     *
     * @param citizenNumber the Turkish national identity number; must consist of exactly 11
     *                      decimal digits and must not be {@code null}.
     * @param fullName      the patient's full name; must not be {@code null}, must not be
     *                      blank, and must be between 3 and 60 characters inclusive.
     * @param phoneNumber   the phone number; must consist of exactly 10 decimal digits and
     *                      must not be {@code null}.
     * @throws IllegalArgumentException if any parameter fails its validation constraint.
     *
     * @apiNote Both {@link #Patient(String, String, String)} and the service-layer update
     *          path invoke this method, ensuring that create and update operations enforce
     *          identical validation constraints.
     *
     */
    public void modifyPatientFields(String citizenNumber, String fullName, String phoneNumber){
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
