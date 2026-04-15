package com.enginertugrul.implant_tracker.model.dto.patient;

import lombok.Getter;




@Getter
public final class PatientViewDTO {

    private final String fullName;
    private final Long citizenNumber;
    private final Long phoneNumber;


    public PatientViewDTO(String fullName, Long citizenNumber, Long phoneNumber) {
        this.fullName = fullName;
        this.citizenNumber = citizenNumber;
        this.phoneNumber = phoneNumber;
    }
}
