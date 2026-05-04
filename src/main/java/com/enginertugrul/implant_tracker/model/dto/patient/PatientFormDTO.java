package com.enginertugrul.implant_tracker.model.dto.patient;


import lombok.Getter;


/**
 * Immutable carrier for raw patient form input — citizen number, full name, and phone number
 */
@Getter
public final class PatientFormDTO {

    private final String citizenNumber;
    private final String fullName;
    private final String phoneNumber;

    public PatientFormDTO(String citizenNumber, String fullName, String phoneNumber) {
        this.citizenNumber = citizenNumber;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }


}
