package com.avalansheee.patient_reminder_logger.service.patient;

import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.model.entity.Patient;

import java.util.List;

public interface IPatientService {

    void createPatient(PatientFormDTO patientFormDTO);
    void deletePatient(int id);
    void updatePatient(PatientFormDTO updatedPatient, long prevCitizenNumber);
    Long getNumberOfPatients();
    Patient getPatientById(int id);
    long getSearchResultCountForPagination(String search, boolean searchMode);
    List<PatientViewDTO> search(int pageIndex, int pageSize, String search, boolean searchMode);
}
