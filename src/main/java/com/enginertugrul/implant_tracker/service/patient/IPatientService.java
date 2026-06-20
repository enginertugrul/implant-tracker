package com.enginertugrul.implant_tracker.service.patient;

import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;

import java.util.List;






/**
 * Defines the patient management contract for the application.
 *
 * <p>A patient record holds identifying information — full name, Turkish
 * citizen number ({@code citizenNumber}), and phone number — and acts as
 * the parent entity for all associated appointments. Domain-level validation
 * is enforced by the
 * {@link com.enginertugrul.implant_tracker.model.entity.Patient} entity;
 * the service layer re-throws {@link IllegalArgumentException} for any
 * business-rule violation without wrapping it.
 *
 * <p>All mutating operations execute within a database transaction managed
 * by the implementation. Callers receive {@link PatientViewDTO} projections
 * rather than domain entities, preventing unintentional lazy-loading outside
 * a persistence context.
 *
 * @see PatientFormDTO
 * @see PatientViewDTO
 * @see com.enginertugrul.implant_tracker.model.entity.Patient
 */
public interface IPatientService {


    /**
     * Registers a new patient using the data provided in {@code patientFormDTO}.
     *
     * <p>All field validation — citizen number format (11 digits), full name
     * length (3–60 characters), and phone number format (10 digits) — is
     * delegated to the {@code Patient} entity constructor. The citizen number
     * must be unique across all patient records.
     *
     * @param patientFormDTO the registration data containing citizen number,
     *                       full name, and phone number; must not be
     *                       {@code null}
     *
     * @throws IllegalArgumentException  if any field fails domain validation
     *                                   enforced by the {@code Patient} entity
     * @throws com.enginertugrul.implant_tracker.exception.DuplicatePatientException  a patient with the same citizen
     *                                   number already exists
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException          if an unexpected infrastructure failure
     *                                   occurs during the operation
     */
    void createPatient(PatientFormDTO patientFormDTO);



    /**
     * Permanently deletes the patient identified by {@code citizenNumber},
     * along with all associated appointments via cascading deletion.
     *
     * <p><b>This operation is irreversible.</b> Because appointments are
     * cascade-deleted at the database level, callers should present a
     * confirmation dialog before invoking this method.
     *
     * @param citizenNumber the unique 11-digit citizen number of the patient
     *                      to delete
     *
     * @throws IllegalArgumentException if no patient with the given citizen
     *                                  number exists
     *
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    void deletePatient(long citizenNumber);




    /**
     * Updates the mutable fields of an existing patient record.
     *
     * <p>The patient is located using {@code prevCitizenNumber}. If the citizen
     * number itself is being changed, {@code prevCitizenNumber} identifies the
     * existing record while the new citizen number is carried inside
     * {@code updatedPatient}. All field validation is delegated to
     * {@link com.enginertugrul.implant_tracker.model.entity.Patient#modifyPatientFields(String, String, String)}.
     *
     * @param updatedPatient     the new field values; must not be {@code null}
     * @param prevCitizenNumber  the citizen number that currently identifies
     *                           the patient record to update
     *
     * @throws IllegalArgumentException  if any updated field fails domain
     *                                   validation, or if no patient with
     *                                   {@code prevCitizenNumber} exists
     * @throws com.enginertugrul.implant_tracker.exception.DuplicatePatientException the new citizen number is already
     *                                   registered to a different patient
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure
     *                                   occurs during the operation
     */
    void updatePatient(PatientFormDTO updatedPatient, long prevCitizenNumber);




    /**
     * Returns the total number of registered patients.
     *
     * @return the total patient count; {@code 0} if no patients exist,
     *         never negative
     *
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure occurs
     */
    Long getNumberOfPatients();




    /**
     * Returns the total number of patients matching the given search term,
     * used to calculate the page count before calling
     * {@link #search(int, int, String, boolean)}.
     *
     * <p>The search is performed either against the full name or the citizen
     * number depending on {@code searchForFullName}. Full-name searches use
     * a partial, case-insensitive match; citizen-number searches use an exact
     * or prefix match.
     *
     * @param search            the search term; must not be {@code null} or blank
     * @param searchForFullName {@code true} to search by full name,
     *                          {@code false} to search by citizen number
     * @return the total number of matching patient records; {@code 0} if none
     *         match, never negative
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure occurs
     */
    long getSearchResultCountForPagination(String search, boolean searchForFullName);





    /**
     * Returns a paginated list of patients matching the given search term.
     *
     * <p>This method is intended to be called after
     * {@link #getSearchResultCountForPagination(String, boolean)} has
     * determined the total result count and the correct page count.
     *
     * @param pageIndex         the 1-based page number to retrieve
     * @param pageSize          the maximum number of results per page
     * @param search            the search term; must not be {@code null} or blank
     * @param searchForFullName {@code true} to search by full name,
     *                          {@code false} to search by citizen number
     *
     * @return a list of {@link PatientViewDTO} instances for the requested page;
     *         never {@code null}, may be empty when the page is beyond the last
     *         result
     *
     * @throws IllegalArgumentException if {@code pageIndex} or {@code pageSize} is less than 1
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure occurs
     */
    List<PatientViewDTO> search(int pageIndex, int pageSize, String search, boolean searchForFullName);





    /**
     * Returns the primary-key identifier of the patient with the given citizen
     * number.
     *
     * @param citizenNumber the unique 11-digit citizen number of the patient
     *
     * @return the internal primary-key ID of the matching patient record
     *
     * @throws IllegalArgumentException if no patient with the given citizen
     *                                  number exists
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    int getPatientIdByCitizenNumber(long citizenNumber);

}
