package com.enginertugrul.implant_tracker.repository.appointment;

import com.enginertugrul.implant_tracker.model.entity.Appointment;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.List;




/**
 * Repository interface that defines the data-access contract for {@link Appointment} entities.
 *
 * <p>All operations require a caller-supplied {@link EntityManager}, meaning transaction
 * boundaries are managed externally.
 * Implementations must not open or commit transactions themselves.
 *
 * <p><b>Status flag semantics</b>
 * <p>The {@code status} boolean field on {@link Appointment} drives the core business
 * distinction used throughout this interface:
 * <ul>
 *   <li>{@code false} — <b>pending</b>: the patient has not yet been notified
 *       about their upcoming scheduled appointment.</li>
 *   <li>{@code true} — <b>notified</b>: the patient has been informed; the
 *       appointment is considered completed from a notification standpoint.</li>
 * </ul>
 *
 * <b>Fetch strategy</b>
 * <p>Because {@link Appointment#getPatient()} is mapped {@code FetchType.EAGER},
 * single-entity lookups (e.g. {@link #getById}) always load the associated
 * {@link com.enginertugrul.implant_tracker.model.entity.Patient}. Collection queries
 * additionally use {@code JOIN FETCH} or an {@code EntityGraph} hint to avoid
 * N+1 select issues.
 *
 * @see AppointmentRepositoryImpl
 */
public interface IAppointmentRepository {



    /**
     * Retrieves a single {@link Appointment} by its primary key.
     *
     * <p>Delegates to {@link EntityManager#find}, which returns {@code null}
     * when no record exists for the given {@code id}. The associated
     * {@link com.enginertugrul.implant_tracker.model.entity.Patient} is loaded
     * eagerly as defined by the entity mapping.
     *
     * @param id the primary key of the appointment to retrieve
     * @param em the active {@link EntityManager} to use; must not be {@code null}
     * @return the matching {@link Appointment}, or {@code null} if not found
     */
    Appointment getById(int id, EntityManager em);



    /**
     * Persists a new {@link Appointment} entity to the database.
     *
     * <p>The provided instance must be a <em>transient</em> (new) entity.
     * The primary key ({@code id}) is assigned by the database upon
     * successful persistence.
     *
     * @param appointment the {@link Appointment} to persist; must not be {@code null},
     *                    and must not already be managed or detached
     * @param em          the active {@link EntityManager} to use; must not be {@code null}
     */
    void save(Appointment appointment, EntityManager em);



    /**
     * Removes an existing {@link Appointment} from the database.
     *
     * @param appointment   the {@link Appointment} to delete; must not be {@code null}
     * @param em            the active {@link EntityManager} to use; must not be {@code null}
     */
    void delete(Appointment appointment, EntityManager em);



    /**
     * Returns the total number of {@link Appointment} records that match the given status.
     *
     * <p>Pass {@code false} to count pending appointments (patient not yet notified),
     * or {@code true} to count notified appointments.
     *
     * @param status {@code false} for pending appointments; {@code true} for notified appointments
     * @param em     the active {@link EntityManager} to use; must not be {@code null}
     * @return the count of appointments with the given status; never {@code null}
     */
    Long countByStatus(boolean status , EntityManager em);



    /**
     * Merges the state of a modified or detached {@link Appointment} entity
     * back into the persistence context.
     *
     * <p>Use this method when updating an appointment that was modified outside
     * the current persistence context (e.g., populated from a form DTO after
     * retrieval in a prior transaction).
     *
     * @param updatedAppointment the {@link Appointment} entity containing updated state;
     *                           must not be {@code null}
     * @param em                 the active {@link EntityManager} to use; must not be {@code null}
     */
    void update(Appointment updatedAppointment, EntityManager em);



    /**
     * Retrieves all <b>pending</b> ({@code status = false}) appointments
     * whose {@code recordDate} matches the given date, with the associated patient
     * eagerly loaded.
     *
     * @param date the record date to filter by; must not be {@code null}
     * @param em   the active {@link EntityManager} to use; must not be {@code null}
     * @return an ordered, possibly empty {@link List} of matching {@link Appointment} entities,
     *         with {@code patient} initialized
     */
    List<Appointment> getAppointmentsForRecordDate(LocalDate date , EntityManager em);



    /**
     * Retrieves all appointments belonging to a specific patient, filtered by status,
     * with the associated patient eagerly loaded.
     *
     * <p>Pass {@code false} for {@code status} to retrieve pending appointments,
     * or {@code true} to retrieve notified ones.
     *
     * @param citizenNumber the 11-digit Turkish national identification number
     *                      of the patient whose appointments to retrieve
     * @param status        {@code false} for pending appointments; {@code true} for notified
     * @param em            the active {@link EntityManager} to use; must not be {@code null}
     * @return a possibly empty {@link List} of matching {@link Appointment} entities,
     *         with {@code patient} initialized
     */
    List<Appointment> getAppointmentsForPatient(long citizenNumber, boolean status, EntityManager em);



    /**
     * Returns a distinct list of dates within a given month range that have at least
     * one pending ({@code status = false}) appointment recorded.
     *
     * @param firstDay the start of the date range (inclusive), usually the first day
     *                 of a month; must not be {@code null}
     * @param lastDay  the end of the date range (inclusive), usually the last day
     *                 of a month; must not be {@code null}
     * @param em       the active {@link EntityManager} to use; must not be {@code null}
     * @return a possibly empty {@link List} of distinct {@link LocalDate} values
     *         within the given range that have at least one pending appointment
     */
    List<LocalDate> getRegisteredDaysOfTheMonth(LocalDate firstDay,LocalDate lastDay, EntityManager em);



    /**
     * Retrieves a paginated list of <b>notified</b> ({@code status = true})
     * appointments, ordered ascending by {@code id}, with the associated patient
     * eagerly loaded.
     *
     * <p>Pagination uses a 1-based page index: passing {@code pageIndex = 1}
     * returns the first page. The offset is calculated as
     * {@code (pageIndex - 1) * pageSize}. Use {@link #countByStatus(boolean, EntityManager)}
     * with {@code status = true} to determine the total number of pages.
     *
     * @param pageIndex the 1-based index of the page to retrieve; must be {@code >= 1}
     * @param pageSize  the maximum number of results per page; must be {@code > 0}
     * @param em        the active {@link EntityManager} to use; must not be {@code null}
     * @return an ordered, possibly empty {@link List} of notified {@link Appointment}
     *         entities, with {@code patient} initialized
     */
    List<Appointment> getNotifiedAppointments(int pageIndex, int pageSize, EntityManager em);



    /**
     * Retrieves all <b>pending</b> ({@code status = false}) appointments
     * whose {@code scheduledDate} is on or before the given target date, ordered
     * ascending by {@code scheduledDate}, with the associated patient eagerly
     * loaded.
     *
     * <p>This method is the primary driver for the reminder/alarm feature: by passing
     * today's date as {@code targetDate}, callers can find every overdue or
     * due-today appointment that still requires patient notification.
     *
     * @param targetDate the upper bound date (inclusive) for the {@code scheduledDate}
     *                   filter; must not be {@code null}
     * @param em         the active {@link EntityManager} to use; must not be {@code null}
     * @return an ordered, possibly empty {@link List} of pending {@link Appointment}
     *         entities whose {@code scheduledDate} is on or before {@code targetDate},
     *         with {@code patient} initialized
     */
    List<Appointment> getPendingAppointmentsUpTo(LocalDate targetDate, EntityManager em);



    /**
     * Returns the number of <b>pending</b> ({@code status = false}) appointments
     * that share the same {@code scheduledDate} and {@code doctorName} as the given
     * arguments.
     *
     * @param scheduledDate the proposed appointment date to check for conflicts;
     *                      must not be {@code null}
     * @param doctorName    the name of the doctor to check against; must not be {@code null}
     * @param em            the active {@link EntityManager} to use; must not be {@code null}
     * @return the number of pending appointments that would conflict with the
     *         given date and doctor; {@code 0} means no overlap
     */
    long getOverlapCount(LocalDate scheduledDate, String doctorName, EntityManager em);






}
