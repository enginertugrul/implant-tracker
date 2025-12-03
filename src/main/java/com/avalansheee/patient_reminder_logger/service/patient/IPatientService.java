package com.avalansheee.patient_reminder_logger.service.patient;

import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;

import java.util.List;

public interface IPatientService {

    void createPatient(PatientFormDTO patientFormDTO);
    void deletePatient(Long citizenNumber);
    void updatePatient(PatientFormDTO updatedPatient, long prevCitizenNumber);
    Long getNumberOfPatients();
    long getSearchResultCountForPagination(String search, boolean searchForFullName);
    List<PatientViewDTO> search(int pageIndex, int pageSize, String search, boolean searchForFullName);
    int getPatientIdByCitizenNumber(Long citizenNumber);
}
