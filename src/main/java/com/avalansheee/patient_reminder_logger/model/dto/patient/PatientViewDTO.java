package com.avalansheee.patient_reminder_logger.model.dto.patient;

import lombok.Getter;




@Getter
public final class PatientViewDTO {

    private final int id;
    private final String fullName;
    private final Long citizenNumber;
    private final Long phoneNumber;


    public PatientViewDTO(int id, String fullName, Long citizenNumber, Long phoneNumber) {
        this.id = id;
        this.fullName = fullName;
        this.citizenNumber = citizenNumber;
        this.phoneNumber = phoneNumber;
    }
}
