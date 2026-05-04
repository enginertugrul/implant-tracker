package com.enginertugrul.implant_tracker.model.dto.appointment;


import lombok.Getter;
import java.time.LocalDate;



/**
 * Immutable full projection of an {@link com.enginertugrul.implant_tracker.model.entity.Appointment}
 * joined with its owning {@link com.enginertugrul.implant_tracker.model.entity.Patient}
 */
@Getter
public final class AppointmentViewDTO {

    private final int id;
    private final String description;
    private final LocalDate recordDate;
    private final String doctorName;
    private final String implantBrand;
    private final LocalDate scheduledDate;
    private final Boolean status;
    private final String fullName;
    private final Long phoneNumber;
    private final Long citizenNumber;


    public AppointmentViewDTO(int id, String description, LocalDate recordDate, String doctorName, String implantBrand, LocalDate scheduledDate,Boolean status, String fullName, Long phoneNumber, Long citizenNumber) {
        this.id = id;
        this.description = description;
        this.recordDate = recordDate;
        this.doctorName = doctorName;
        this.implantBrand = implantBrand;
        this.scheduledDate = scheduledDate;
        this.status = status;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.citizenNumber = citizenNumber;
    }
}
