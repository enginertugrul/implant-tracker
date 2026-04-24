package com.enginertugrul.implant_tracker.service.patient;

import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;

import java.util.List;

public interface IPatientService {

    void createPatient(PatientFormDTO patientFormDTO);
    void deletePatient(long citizenNumber);
    void updatePatient(PatientFormDTO updatedPatient, long prevCitizenNumber);
    Long getNumberOfPatients();
    long getSearchResultCountForPagination(String search, boolean searchForFullName);
    List<PatientViewDTO> search(int pageIndex, int pageSize, String search, boolean searchForFullName);
    int getPatientIdByCitizenNumber(long citizenNumber);
}
