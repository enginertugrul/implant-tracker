package com.avalansheee.patient_reminder_logger.repository.appointment;

import com.avalansheee.patient_reminder_logger.model.entity.Appointment;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;


import java.time.LocalDate;
import java.util.List;

public class AppointmentRepositoryImpl implements IAppointmentRepository {


    @Override
    public Appointment getById(int id, EntityManager em) {
        return em.find(Appointment.class, id);
    }

    @Override
    public void delete(Integer appointmentId , EntityManager em) {
        try {
            Appointment managedAppointment = em.find(Appointment.class, appointmentId);
            if (managedAppointment == null) {
                throw new IllegalArgumentException("Seçilen randevu bulunamadı.");
            }
            em.remove(managedAppointment);

        } catch (Exception e) {
            throw e;
        }

    }

    @Override
    public void save(Appointment appointment , EntityManager em) {
        em.persist(appointment);
    }


    @Override
    public Long countByStatus(Boolean status, EntityManager em) {

        TypedQuery<Long> typedQuery = em.createQuery("""
                SELECT COUNT(a) FROM Appointment a WHERE a.status =:status
                """, Long.class);
        typedQuery.setParameter("status", status);
        return typedQuery.getSingleResult();

    }

    @Override
    public void update(Appointment updatedAppointment, EntityManager em) {
        em.merge(updatedAppointment);
    }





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




    @Override
    public List<Appointment> getAppointmentsForPatient(Long citizenNumber, boolean status, EntityManager em) {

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


    @Override
    public Long getOverlapCount(LocalDate scheduledDate, String doctorName, EntityManager em) {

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
