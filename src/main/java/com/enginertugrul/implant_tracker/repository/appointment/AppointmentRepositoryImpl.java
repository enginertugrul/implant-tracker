package com.enginertugrul.implant_tracker.repository.appointment;

import com.enginertugrul.implant_tracker.model.entity.Appointment;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;


import java.time.LocalDate;
import java.util.List;

/**
 * Implements the {@link IAppointmentRepository} contract for JPA-based data access operations on {@link Appointment} entities.
 *
 * <p>This implementation executes persistence operations using standard JPA {@link EntityManager} methods,
 * Java Persistence Query Language (JPQL), and the JPA Criteria API. It handles fundamental lifecycle events
 * including persisting new appointment records, updating existing ones, and complex queries such as paginated
 * retrieval and date range filtering.
 *
 * <p>All operations within this class are stateless and transaction-agnostic. Transaction boundaries and
 * persistence contexts must be managed by the caller by passing an active {@code EntityManager} into each method.
 *
 * @see IAppointmentRepository
 * @see Appointment
 * @see EntityManager
 */
public class AppointmentRepositoryImpl implements IAppointmentRepository {


    /**
     * {@inheritDoc}
     */
    @Override
    public Appointment getById(int id, EntityManager em) {
        return em.find(Appointment.class, id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Appointment appointment , EntityManager em) {
            em.remove(appointment);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Appointment appointment , EntityManager em) {
        em.persist(appointment);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Long countByStatus(boolean status, EntityManager em) {

        TypedQuery<Long> typedQuery = em.createQuery("""
                SELECT COUNT(a) FROM Appointment a WHERE a.status =:status
                """, Long.class);
        typedQuery.setParameter("status", status);
        return typedQuery.getSingleResult();

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void update(Appointment updatedAppointment, EntityManager em) {
        em.merge(updatedAppointment);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Appointment> getAppointmentsForRecordDate(LocalDate recordDate, EntityManager em) {

        TypedQuery<Appointment> typedQuery = em.createQuery("""
                    SELECT a FROM Appointment a
                    JOIN FETCH a.patient
                    WHERE a.recordDate =:recordDate
                    AND a.status = false
                """, Appointment.class);
        typedQuery.setParameter("recordDate", recordDate);
        return typedQuery.getResultList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<LocalDate> getRegisteredDaysOfTheMonth(LocalDate firstDayOfMonth, LocalDate lastDayOfMonth, EntityManager em) {

        TypedQuery<LocalDate> typedQuery = em.createQuery("""
        SELECT DISTINCT a.recordDate FROM Appointment a
        WHERE a.recordDate BETWEEN :firstDay AND :lastDay
        AND a.status = false
        """,LocalDate.class);
        typedQuery.setParameter("firstDay",firstDayOfMonth);
        typedQuery.setParameter("lastDay",lastDayOfMonth);
        return typedQuery.getResultList();
    }

    /**
     * {@inheritDoc}
     *
     * @implNote Uses an {@link EntityGraph} hint to eagerly fetch the associated {@code patient} and prevent N+1 select issues.
     */
    @Override
    public List<Appointment> getAppointmentsForPatient(long citizenNumber, boolean status, EntityManager em) {

        EntityGraph<?> entityGraph = em.createEntityGraph(Appointment.class);
        entityGraph.addAttributeNodes("patient");

        return em.createQuery("""
                        SELECT a FROM Appointment a
                        WHERE patient.citizenNumber = :citizenNumber
                        AND a.status = :status
                        """, Appointment.class)
                .setHint("jakarta.persistence.loadgraph",entityGraph)
                .setParameter("citizenNumber",citizenNumber)
                .setParameter("status", status).getResultList();

    }

    /**
     * {@inheritDoc}
     *
     * @implNote Uses a {@code JOIN FETCH} clause to eagerly load the associated {@code patient} entity
     *           and sets dynamic pagination offsets.
     */
    @Override
    public List<Appointment> getNotifiedAppointments(int pageIndex, int pageSize, EntityManager em) {

        TypedQuery<Appointment> typedQuery = em.createQuery("""
                SELECT a FROM Appointment a
                JOIN FETCH a.patient
                WHERE a.status = true
                ORDER BY a.id
                """, Appointment.class);
        typedQuery.setFirstResult((pageIndex-1)*pageSize); // offset
        typedQuery.setMaxResults(pageSize); // limit

        return typedQuery.getResultList();
    }

    /**
     * {@inheritDoc}
     *
     * @implNote Uses the JPA Criteria API to dynamically construct a range query based on the target date,
     *           and eagerly fetches the associated {@code patient} via an inner join.
     */
    @Override
    public List<Appointment> getPendingAppointmentsUpTo(LocalDate targetDate, EntityManager em) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Appointment> criteriaQuery = cb.createQuery(Appointment.class);
        Root<Appointment> appointmentRoot = criteriaQuery.from(Appointment.class);
        appointmentRoot.fetch("patient", JoinType.INNER);

        Predicate rangePredicate = cb.lessThanOrEqualTo(appointmentRoot.get("scheduledDate"),targetDate);
        Predicate statusPredicate = cb.equal(appointmentRoot.get("status"),false);


        criteriaQuery.select(appointmentRoot).where(cb.and(rangePredicate,statusPredicate)).orderBy(cb.asc(appointmentRoot.get("scheduledDate")));
        return em.createQuery(criteriaQuery)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getOverlapCount(LocalDate scheduledDate, String doctorName, EntityManager em) {

        TypedQuery<Long> overlappedQuery = em.createQuery("""
        SELECT COUNT(a) FROM Appointment a
        WHERE a.scheduledDate = :scheduledDate
        AND a.doctorName = :doctorName
        AND a.status = false
        """, Long.class);

        overlappedQuery.setParameter("scheduledDate", scheduledDate);
        overlappedQuery.setParameter("doctorName", doctorName);

        return overlappedQuery.getSingleResult();
    }

}
