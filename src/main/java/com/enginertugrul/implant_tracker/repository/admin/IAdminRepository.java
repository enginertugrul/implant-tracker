package com.enginertugrul.implant_tracker.repository.admin;



import com.enginertugrul.implant_tracker.model.entity.Admin;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;




/**
 * Repository interface that defines the data-access contract for {@link Admin} entities.
 *
 * <p>All operations require a caller-supplied {@link EntityManager}, meaning transaction
 * boundaries are managed externally. Implementations must not open or commit transactions themselves.
 *
 * <p> <b>Username normalization</b>
 * <p>The {@link Admin} entity stores usernames in lowercase and trims leading/trailing
 * whitespace at construction time. Callers of {@link #findByUsername} are expected to
 * normalize the username (e.g. {@code username.trim().toLowerCase()}) before passing
 * it to repository methods, to ensure consistent lookups against the stored value.
 *
 * <p> <b>Password storage</b>
 * <p>This repository deals exclusively with pre-hashed password values. Raw passwords
 * are never passed to or stored by any method in this interface. Hashing and
 * verification are the responsibility of the service layer via a
 * {@code PasswordHasher}.
 *
 * @see AdminRepositoryImpl
 */
public interface IAdminRepository {



    /**
     * Persists a new {@link Admin} entity to the database.
     *
     * <p>The provided instance must be a transient (new) entity.
     * The primary key ({@code id}) is assigned by the database upon successful
     * persistence. The {@code username} field carries a {@code UNIQUE} database
     * constraint; callers should be prepared to handle a
     * {@link org.hibernate.exception.ConstraintViolationException} if a duplicate
     * username is submitted, and translate it to a domain-level exception at the
     * service layer.
     *
     * @param admin the {@link Admin} entity to persist; must not be {@code null}
     *              and must not already be managed or detached
     * @param em    the active {@link EntityManager} to use; must not be {@code null}
     */
    void save(Admin admin, EntityManager em);



    /**
     * Removes an existing {@link Admin} from the database.
     *
     *
     * @param admin the {@link Admin} to delete; must not be {@code null}
     * @param em the active {@link EntityManager} to use; must not be {@code null}
     * @throws IllegalArgumentException if no admin exists with the given {@code id}
     */
    void delete(Admin admin, EntityManager em);



    /**
     * Retrieves all {@link Admin} entities from the database, ordered ascending
     * by {@code id}.
     *
     * @param em the active {@link EntityManager} to use; must not be {@code null}
     * @return an ordered, possibly empty {@link List} of all {@link Admin} entities
     */
    List<Admin> getAll(EntityManager em);



    /**
     * Returns the total number of {@link Admin} records in the database.
     *
     * @param em the active {@link EntityManager} to use; must not be {@code null}
     * @return the total admin count; never {@code null}
     */
    Long count(EntityManager em);



    /**
     * Looks up a single {@link Admin} by their unique username.
     *
     * <p>Returns an {@link Optional} rather than throwing on a miss, allowing the
     * service layer to decide how to handle the absent-admin case — for example,
     * raising an {@code AuthenticationException} during login, or an
     * {@link IllegalArgumentException} during deletion.
     *
     * <p>The query uses {@code setMaxResults(1)} as a safeguard, though the
     * {@code UNIQUE} database constraint on {@code username} guarantees at most
     * one result in practice.
     *
     * <p><b>Important:</b> the {@code username} parameter must already
     * be normalized (trimmed and lowercased) by the caller before this method is
     * invoked, to match the value stored by the {@link Admin} entity.
     *
     * @param username the normalized (trimmed, lowercase) username to search for;
     *                 must not be {@code null}
     * @param em       the active {@link EntityManager} to use; must not be {@code null}
     * @return an {@link Optional} containing the matching {@link Admin}, or
     *         {@link Optional#empty()} if no admin with the given username exists
     */
    Optional<Admin> findByUsername(String username, EntityManager em);



    /**
     * Updates the {@code lastLogin} timestamp of the specified admin using a
     * direct JPQL {@code UPDATE} query, bypassing the persistence context.
     *
     * <p>Unlike {@link #save} or the update pattern used in other repositories,
     * this method issues a bulk JPQL update statement rather than merging a
     * managed entity. This is intentional: during login the admin entity is
     * detached immediately after this call, so there is no need to load and track
     * the full entity just to update a single field.
     *
     * <p>Because this is a bulk update, it operates directly on the database and
     * bypasses any first-level cache. Callers should be aware that any currently
     * managed {@link Admin} instance with the same {@code id} in the persistence
     * context will not reflect this change until refreshed.
     *
     * @param id        the primary key of the admin whose last-login timestamp to update
     * @param lastLogin the {@link LocalDateTime} to record as the last login time;
     *                  must not be {@code null}
     * @param em        the active {@link EntityManager} to use; must not be {@code null}
     */
    void updateLastLogin(int id, LocalDateTime lastLogin, EntityManager em);





}
