package com.avalansheee.patient_reminder_logger.model.dto.patient;


import lombok.Getter;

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
