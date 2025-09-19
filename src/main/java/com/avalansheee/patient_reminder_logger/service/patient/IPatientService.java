package com.avalansheee.patient_reminder_logger.service.patient;

import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;

import java.util.List;

public interface IPatientService {

    void createPatient(PatientFormDTO patientFormDTO);
    void deletePatient(int id);
    void updatePatient(PatientFormDTO updatedPatient);
    Long getNumberOfPatients();
    List<PatientViewDTO> searchPatients(String search);
    Patient getPatientById(int id);
}
