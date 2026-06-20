package com.enginertugrul.implant_tracker.service.appointment;

import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.appointment.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;

/**
 * Defines the appointment-management contract for the application.
 *
 * <p><b>Core concepts</b>
 * <ul>
 *   <li><b>Record date ({@code recordDate})</b> – the date the appointment was
 *       originally created or logged.</li>
 *   <li><b>Scheduled date ({@code scheduledDate})</b> – the date the implant
 *       procedure is planned to happen. It must be strictly after the record date
 *       unless the appointment is already notified.</li>
 *   <li><b>Status / Notified flag</b> – indicates whether the patient has been
 *       informed about the procedure. When {@code true} the scheduled date may
 *       be in the past; when {@code false} the scheduled date must be in the
 *       future relative to the record date and to today.</li>
 * </ul>
 *
 * <p>All mutating operations are expected to run inside a database transaction.
 * Domain-level validation is enforced by the
 * {@link com.enginertugrul.implant_tracker.model.entity.Appointment} entity,
 * so the service layer may re-throw {@link IllegalArgumentException} for
 * business-rule violations.
 *
 * <p>Callers receive <b>view projections</b> (e.g. {@link AppointmentViewDTO},
 * {@link AlarmedAppointmentDTO}, {@link UpcomingAppointmentDTO}) that combine
 * appointment fields with selected patient data, shielding clients from JPA
 * entities and lazy-loading concerns.
 *
 * @see AppointmentFormDTO
 * @see AppointmentViewDTO
 * @see AppointmentReminderSummaryDTO
 * @see AlarmedAppointmentDTO
 * @see UpcomingAppointmentDTO
 * @see com.enginertugrul.implant_tracker.model.entity.Appointment
 */
public interface IAppointmentService {






    /**
     * Creates a new appointment for the given patient and returns the generated
     * appointment ID.
     *
     * @param appointmentFormDTO the appointment data (record date, description,
     *                           doctor, brand, scheduled date, status);
     *                           must not be {@code null}
     * @param patientId          the primary-key identifier of the patient this
     *                           appointment belongs to
     *
     * @return the unique identifier of the newly created appointment
     *
     * @throws IllegalArgumentException if any field fails domain validation
     *                                  enforced by the {@code Appointment} entity
     *                                  (e.g. blank description, illogical dates)
     * @throws ServiceException         if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    int createAppointment(AppointmentFormDTO appointmentFormDTO, int patientId);




    /**
     * Permanently deletes the appointment identified by {@code appointmentId}.
     *
     * <p><b>This operation is irreversible.</b> Callers should present a
     * confirmation dialog before invoking this method.
     *
     * <p>If no appointment with the given ID exists, the operation fails with
     * an {@link IllegalArgumentException}.
     *
     * @param appointmentId the ID of the appointment to delete
     *
     * @throws IllegalArgumentException if no appointment with the given ID exists
     * @throws ServiceException         if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    void deleteAppointment(int appointmentId);




    /**
     * Updates all mutable fields of an existing appointment.
     *
     * <p>The new values are applied via the entity's own validation logic;
     * the same domain rules enforced on creation are therefore enforced here.
     *
     * @param updatedAppointmentForm the new field values; must not be {@code null}
     * @param appointmentId          the ID of the appointment to modify
     *
     * @throws IllegalArgumentException if any updated field fails domain validation
     * @throws ServiceException         if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    void updateAppointment(AppointmentFormDTO updatedAppointmentForm,int appointmentId);




    /**
     * Returns the total number of appointments having the given notified status.
     *
     * @param status {@code true} to count notified appointments,
     *               {@code false} to count pending ones
     *
     * @return the count, never negative
     *
     * @throws ServiceException if an unexpected infrastructure failure occurs
     */
    Long getNumberOfAppointmentsByStatus(boolean status);




    /**
     * Retrieves all pending appointments that share the specified record date,
     * together with the associated patient's data.
     *
     * @param chosenDate the record date to filter on; must not be {@code null}
     *
     * @return a list of {@link AppointmentViewDTO} instances; never {@code null},
     *         may be empty
     *
     * @throws ServiceException if an unexpected infrastructure failure occurs
     */
    List<AppointmentViewDTO> getAppointmentsForChosenRecordDate(LocalDate chosenDate);




    /**
     * Retrieves appointments for a specific patient, filtered by notified status.
     *
     * @param citizenNumber the patient's unique citizen number
     * @param status        {@code true} for notified appointments,
     *                      {@code false} for pending ones
     *
     * @return a list of {@link AppointmentViewDTO} instances; never {@code null},
     *         may be empty
     *
     * @throws ServiceException if an unexpected infrastructure failure occurs
     */
    List<AppointmentViewDTO> getAppointmentsForPatient(long citizenNumber,boolean status);




    /**
     * Returns the set of calendar days (1-based) within the given month that
     * have at least one pending appointment recorded against them.
     *
     * <p>The returned set contains {@link Integer} values in the range 1–31
     * representing the day of the month. It may be empty if no appointments
     * exist for the month.
     *
     * @param yearMonth the month to query; must not be {@code null}
     *
     * @return a {@link HashSet} of day-of-month integers; never {@code null}
     *
     * @throws IllegalArgumentException if {@code yearMonth} is {@code null}
     * @throws ServiceException         if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    HashSet<Integer> getRegisteredDaysOfTheMonthAsInteger(YearMonth yearMonth);




    /**
     * Returns a paginated list of notified (completed) appointments ordered
     * by ID ascending.
     *
     * <p><b>Pagination is 1-based.</b> Passing {@code pageIndex} or
     * {@code pageSize} less than {@code 1} throws an
     * {@link IllegalArgumentException}.
     *
     * @param pageIndex the 1-based page number to retrieve
     * @param pageSize  the maximum number of results per page
     *
     * @return a list of {@link AppointmentViewDTO} for the requested page;
     *         never {@code null}, may be empty when the page is beyond the
     *         last result
     *
     * @throws IllegalArgumentException if {@code pageIndex < 1} or
     *                                  {@code pageSize < 1}
     * @throws ServiceException         if an unexpected infrastructure failure
     *                                  occurs during the operation
     */
    List<AppointmentViewDTO> getNotifiedAppointments(int pageIndex, int pageSize);




    /**
     * Builds a reminder summary for pending appointments whose scheduled date
     * falls on or before {@code today + daysLookAhead}.
     *
     * <p>The summary splits results into two lists:
     * <ul>
     *   <li><b>Alarmed</b> – appointments whose scheduled date is today or
     *       earlier (overdue).</li>
     *   <li><b>Upcoming</b> – appointments whose scheduled date is strictly
     *       in the future.</li>
     * </ul>
     *
     * <p>Passing {@code 0} returns only appointments due today or already
     * overdue. Passing a negative value returns only overdue appointments.
     * Neither value throws an exception.
     *
     * @param daysLookAhead the number of days from today to include in the
     *                      upcoming window; {@code 0} or negative values are
     *                      accepted and narrow the result set
     *
     * @return an {@link AppointmentReminderSummaryDTO} containing both lists;
     *         never {@code null}, but the inner lists may be empty
     *
     * @throws ServiceException if an unexpected infrastructure failure occurs
     */
    AppointmentReminderSummaryDTO getReminderSummary(int daysLookAhead);




    /**
     * Counts the number of pending appointments that share both the given
     * scheduled date and doctor name, used to detect scheduling conflicts
     * before creating or updating an appointment.
     *
     * @param scheduledDate the scheduled date to check; must not be {@code null}
     * @param doctorName    the doctor's name to check; must not be {@code null}
     *                      or blank
     *
     * @return the number of overlapping pending appointments; {@code 0} if none
     *
     * @throws ServiceException if an unexpected infrastructure failure occurs
     */
    int getOverlapCountOnScheduledDate(LocalDate scheduledDate, String doctorName);




    /**
     * Computes a new scheduled date based on prior scheduling information and
     * a user-supplied day adjustment.
     *
     * <p><b>Algorithm:</b>
     * <ul>
     *   <li>If {@code prevRecordDate} and {@code prevScheduledDate} are both
     *       {@code null} (first scheduling), the result is
     *       {@code recordDate + daysToAdd}.</li>
     *   <li>If a prior scheduling exists, the original offset between
     *       {@code prevRecordDate} and {@code prevScheduledDate} is preserved,
     *       the day shift between the old and new {@code recordDate} is added,
     *       and finally {@code daysToAdd} is applied. This keeps the appointment
     *       consistent with its original scheduling offset while allowing
     *       relative shifts and manual adjustments.</li>
     * </ul>
     *
     * @param prevRecordDate    the previous record date; {@code null} signals
     *                          first scheduling
     * @param recordDate        the current record date; must not be {@code null}
     * @param prevScheduledDate the previous scheduled date; {@code null} signals
     *                          first scheduling
     * @param daysToAdd         a string representation of the integer number of
     *                          days to add; negative values subtract days;
     *                          must be parseable as an {@code int}
     *
     * @return the calculated scheduled date; never {@code null}
     *
     * @throws IllegalArgumentException if {@code recordDate} is {@code null}
     *                                  or {@code daysToAdd} is not a valid integer
     */
    LocalDate calculateScheduledDate(LocalDate prevRecordDate, LocalDate recordDate, LocalDate prevScheduledDate, String daysToAdd);




    /**
     * Retrieves full details of a single appointment by its ID.
     *
     * @param appointmentId the unique identifier of the appointment
     *
     * @return the corresponding {@link AppointmentViewDTO}; never {@code null}
     *
     * @throws ServiceException if no appointment with the given ID exists or
     *                          if an unexpected infrastructure failure occurs
     */
    AppointmentViewDTO getAppointmentDetails(int appointmentId);










}
