package com.enginertugrul.implant_tracker.repository.patient;


import com.enginertugrul.implant_tracker.model.entity.Patient;
import jakarta.persistence.EntityManager;
import java.util.List;



/**
 * Repository interface that defines the data-access contract for {@link Patient} entities.
 *
 * <p>All operations require a caller-supplied {@link EntityManager}, which means
 * transaction boundaries are managed externally. Implementations must not open or
 * commit transactions themselves.
 *
 * <p>Supported search fields for query methods are:
 * <ul>
 *   <li>{@code "fullName"} – case-sensitive {@code LIKE} match ({@code %term%})</li>
 *   <li>{@code "citizenNumber"} – prefix {@code LIKE} match ({@code term%})</li>
 * </ul>
 *
 * @see PatientRepositoryImpl
 */
public interface IPatientRepository {




    /**
     * Persists a new {@link Patient} entity to the database.
     *
     * <p>The provided {@code patient} instance must be a <em>new</em> (transient)
     * entity. The primary key ({@code id}) is assigned by the database upon
     * successful persistence.
     *
     * @param patient the {@link Patient} entity to persist; must not be {@code null}
     *                and must not already be managed or detached
     * @param em      the active {@link EntityManager} to use; must not be {@code null}
     */
    void save(Patient patient, EntityManager em);



    /**
     * Removes an existing {@link Patient} entity from the database.
     *
     * <p>The {@code patient} instance must be a <em>managed</em> entity within
     * the given {@link EntityManager}'s persistence context. Due to the
     * {@code CascadeType.ALL} configured on the {@code appointments} association,
     * all related {@link com.enginertugrul.implant_tracker.model.entity.Appointment}
     * records will also be deleted.
     *
     * @param patient the managed {@link Patient} entity to remove; must not be {@code null}
     * @param em      the active {@link EntityManager} to use; must not be {@code null}
     */
    void delete(Patient patient, EntityManager em);



    /**
     * Merges the state of a detached or modified {@link Patient} entity back
     * into the persistence context.
     *
     * <p>Use this method when updating an entity that was modified outside
     * the current persistence context (e.g., populated from a form DTO).
     *
     * @param patient the {@link Patient} entity containing updated state;
     *                must not be {@code null}
     * @param em      the active {@link EntityManager} to use; must not be {@code null}
     */
    void update (Patient patient, EntityManager em);



    /**
     * Returns the total number of {@link Patient} records in the database.
     *
     * @param em the active {@link EntityManager} to use; must not be {@code null}
     *
     * @return the total patient count as a {@link Long}; never {@code null}
     */
    Long count(EntityManager em);



    /**
     * Looks up a single {@link Patient} by their unique citizen number,
     * without initializing lazily-loaded associations.
     *
     * <p>The {@code appointments} collection on the returned entity is
     * intentionally left as an uninitialized proxy (lazy fetch). Accessing
     * it outside an active persistence context will result in a
     * {@code LazyInitializationException}. Callers that require appointment
     * data must do so within the same transaction.
     *
     * @param citizenNumber the 11-digit Turkish national identification number
     *                      of the patient to look up
     * @param em            the active {@link EntityManager} to use; must not be {@code null}
     *
     * @return the matching {@link Patient} entity
     *
     * @throws jakarta.persistence.NoResultException    if no patient exists with the given citizen number
     * @throws jakarta.persistence.NonUniqueResultException if more than one result is found
     *                                                      (should not occur given the {@code UNIQUE}
     *                                                      database constraint)
     */
    Patient findByCitizenNumLazily(long citizenNumber, EntityManager em);



    /**
     * Returns the number of {@link Patient} records that match a search term
     * on the specified field.
     *
     * <p>This method is intended to be paired with
     * {@link #findByFieldPaginated(int, int, String, String, EntityManager)}
     * to compute total page counts before fetching a page of results.
     *
     * <p>The matching strategy depends on the {@code searchedField}:
     * <ul>
     *   <li>{@code "fullName"} – counts rows where the full name contains
     *       {@code search} (substring match)</li>
     *   <li>{@code "citizenNumber"} – counts rows where the citizen number
     *       starts with {@code search} (prefix match)</li>
     * </ul>
     *
     * @param search        the search term to match against; must not be {@code null}
     * @param searchedField the entity field to search on; must be either
     *                      {@code "fullName"} or {@code "citizenNumber"}
     * @param em            the active {@link EntityManager} to use; must not be {@code null}
     *
     * @return the number of {@link Patient} records matching the given criteria
     *
     * @throws RuntimeException if {@code searchedField} is not a recognized value
     */
    long countSearchResults(String search,String searchedField ,EntityManager em);



    /**
     * Retrieves a single page of {@link Patient} entities that match a search
     * term on the specified field, ordered ascending by {@code id}.
     *
     * <p>Pagination uses a 1-based page index: passing {@code pageIndex = 1}
     * returns the first page. The offset is calculated as
     * {@code (pageIndex - 1) * pageSize}.
     *
     * <p>The matching strategy depends on the {@code searchedField}:
     * <ul>
     *   <li>{@code "fullName"} – returns patients whose full name contains
     *       {@code search} (substring match)</li>
     *   <li>{@code "citizenNumber"} – returns patients whose citizen number
     *       starts with {@code search} (prefix match)</li>
     * </ul>
     *
     * <p>To retrieve <em>all</em> patients on a given page without filtering,
     * pass an empty string as {@code search}.
     *
     * @param pageIndex     the 1-based index of the page to retrieve; must be {@code >= 1}
     * @param pageSize      the maximum number of results per page; must be {@code > 0}
     * @param search        the search term to match against; must not be {@code null}
     * @param searchedField the entity field to search on; must be either
     *                      {@code "fullName"} or {@code "citizenNumber"}
     * @param em            the active {@link EntityManager} to use; must not be {@code null}
     *
     * @return an ordered, possibly empty {@link List} of matching {@link Patient} entities
     *
     * @throws RuntimeException if {@code searchedField} is not a recognized value
     */
    List<Patient> findByFieldPaginated(int pageIndex, int pageSize, String search, String searchedField, EntityManager em);



}
