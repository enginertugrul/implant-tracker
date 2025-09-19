package com.avalansheee.patient_reminder_logger.di.aware;

import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;

public interface PatientServiceAware {

    void setPatientService(IPatientService patientService);

}
