package com.enginertugrul.implant_tracker.exception;


/**
 * <p>Signals a duplicate patient identifier constraint violation with a caller-supplied message.
 *
 * <p>{@code DuplicatePatientException} is thrown when a patient creation or update attempt would
 * violate uniqueness constraints, such as a repeated citizen number, and the message typically
 * includes the conflicting identifier.
 *
 * @see com.enginertugrul.implant_tracker.service.patient.IPatientService
 * @see com.enginertugrul.implant_tracker.service.patient.PatientServiceImpl
 * @see RuntimeException
 */
public class DuplicatePatientException extends RuntimeException {

    public DuplicatePatientException(String message) {
        super(message);
    }

    public DuplicatePatientException(String message, Throwable cause) {
        super(message, cause);
    }
}
