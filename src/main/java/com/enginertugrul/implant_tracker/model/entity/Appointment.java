package com.enginertugrul.implant_tracker.model.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;




/**
 * JPA entity persisted to the {@code appointments} database table, representing a single
 * dental-implant follow-up appointment associated with a {@link Patient}.
 *
 * <p>All mutable fields are validated through private guard methods. Because
 * {@code validateRecordDate} and {@code validateScheduledDate} both read {@code this.status}
 * to enforce cross-field consistency rules, {@code status} <b>must be assigned before</b>
 * either date field is validated. {@link #modifyAppointmentFields} preserves this ordering
 * and is the only path through which field values may be set or changed after construction.
 *
 * <p>The {@code patient} association is fetched {@code EAGER}; every load of an
 * {@code Appointment} will also load its owning {@link Patient}.
 *
 * <p>The no-argument constructor is {@code PROTECTED} and exists solely to satisfy the
 * JPA specification. Application code must use
 * {@link Appointment#Appointment(String, LocalDate, String, String, Boolean, LocalDate, Patient)}.
 *
 * @see com.enginertugrul.implant_tracker.service.appointment.AppointmentServiceImpl
 * @see com.enginertugrul.implant_tracker.repository.appointment.AppointmentRepositoryImpl
 * @see Patient
 *
 * @implNote The validation order inside {@link #modifyAppointmentFields} is intentional
 * and must be preserved: {@code status} is assigned first so that
 * {@code validateRecordDate} and {@code validateScheduledDate} can read the already-set
 * {@code this.status} when applying their cross-field consistency checks. Reordering these
 * calls will silently break those checks.
 *
 */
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




    /**
     * Constructs a fully validated {@code Appointment} by delegating all field validation
     * to {@link #modifyAppointmentFields} and then assigning the owning {@link Patient}.
     *
     * @param description   a free-text description of the appointment; must not be
     *                      {@code null}, must not be blank, and must not exceed 255
     *                      characters.
     * @param recordDate    the date on which this appointment record was created; must not
     *                      be {@code null}. If {@code status} is {@code true}, this date
     *                      must not be after today.
     * @param doctorName    the name of the treating doctor; must not be {@code null}, must
     *                      not be blank, and must not exceed 50 characters.
     * @param implantBrand  the brand name of the dental implant; must not be {@code null},
     *                      must not be blank, and must not exceed 50 characters.
     * @param status        {@code true} if appointment information has already been
     *                      communicated to the patient; {@code false} if the appointment is
     *                      still pending. Must not be {@code null}.
     * @param scheduledDate the planned date of the follow-up; must not be {@code null}. If
     *                      {@code status} is {@code false}, this date must be strictly after
     *                      {@code recordDate}. If {@code status} is {@code true}, this date
     *                      must not be in the future.
     * @param patient       the {@link Patient} this appointment belongs to; must not be
     *                      {@code null}.
     * @throws IllegalArgumentException if any parameter fails its validation constraint.
     */
    public Appointment(String description, LocalDate recordDate, String doctorName, String implantBrand, Boolean status, LocalDate scheduledDate, Patient patient) {
        modifyAppointmentFields(description,recordDate,doctorName,implantBrand,status,scheduledDate);
        this.patient = patient;
    }




    /**
     * Validates and replaces all appointment fields except {@code patient} and {@code id}.
     *
     * <p>Validation is applied in a fixed order: {@code status} is set first because
     * {@code validateRecordDate} and {@code validateScheduledDate} consult
     * {@code this.status} when checking cross-field consistency. Changing this order will
     * silently break those checks.
     *
     * @param description   a free-text description; must not be {@code null}, must not be
     *                      blank, and must not exceed 255 characters.
     * @param recordDate    the record creation date; must not be {@code null}. If
     *                      {@code status} is {@code true}, must not be after today.
     * @param doctorName    the treating doctor's name; must not be {@code null}, must not
     *                      be blank, and must not exceed 50 characters.
     * @param implantBrand  the implant brand name; must not be {@code null}, must not be
     *                      blank, and must not exceed 50 characters.
     * @param status        {@code true} if appointment information has been delivered,
     *                      {@code false} if the appointment is pending; must not be
     *                      {@code null}.
     * @param scheduledDate the planned follow-up date; must not be {@code null}. If
     *                      {@code status} is {@code false}, must be strictly after
     *                      {@code recordDate}. If {@code status} is {@code true}, must not
     *                      be in the future.
     * @throws IllegalArgumentException if any parameter fails its validation constraint.
     */
    public void modifyAppointmentFields(String description, LocalDate recordDate, String doctorName, String implantBrand, Boolean status,LocalDate scheduledDate) {
        this.status = validateStatus(status);
        this.description = validateDescription(description);
        this.recordDate = validateRecordDate(recordDate);
        this.doctorName = validateDoctorName(doctorName);
        this.implantBrand = validateImplantBrand(implantBrand);
        this.scheduledDate = validateScheduledDate(scheduledDate);
    }



    /**
     * Calculates the number of whole days from {@code today} until {@code scheduledDate}.
     *
     * <p>The result is computed using {@link java.time.temporal.ChronoUnit#DAYS}. A negative value
     * indicates that the scheduled date has already passed.
     *
     * @param today the date to count from; must not be {@code null}
     * @return the signed number of days between {@code today} and {@code scheduledDate}
     * @throws NullPointerException if {@code today} is {@code null}
     * @apiNote Pass the same date that was used to select the appointment, so that the result matches that
     * selection, also around midnight.
     */
    public Short calculateRemainingForScheduleDate(LocalDate today) {
        return (short) ChronoUnit.DAYS.between(today, this.scheduledDate);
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




}

