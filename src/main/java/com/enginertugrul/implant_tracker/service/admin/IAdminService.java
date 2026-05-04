package com.enginertugrul.implant_tracker.service.admin;

import com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminViewDTO;
import java.util.List;

/**
 * Defines the administrative account management contract for the application.
 *
 * <p>An admin account controls access to the application. This service is responsible
 * for the full lifecycle of admin accounts: registration, authentication, retrieval,
 * counting, and deletion. All mutating operations are executed within a database
 * transaction managed by the implementation.
 *
 * <p>Implementations must ensure that passwords are <b>never stored in plaintext</b>.
 * The {@link AdminFormDTO} carries the raw password only as far as the service boundary;
 * hashing is the implementation's responsibility before any persistence call.
 *
 * <p>Callers receive {@link AdminViewDTO} projections rather than domain entities,
 * ensuring that sensitive fields such as password hashes are never exposed beyond
 * this layer.
 *
 * @see AdminServiceImpl
 * @see AdminFormDTO
 * @see AdminViewDTO
 */
public interface IAdminService {

    /**
     * Registers a new admin account using the credentials provided in {@code adminFormDTO}.
     *
     * <p>The raw password carried by {@code adminFormDTO} is validated for minimum
     * length and then hashed by the implementation before being persisted. The
     * {@link AdminFormDTO#getUsername()} value is normalized to lowercase and trimmed
     * before storage, as enforced by the {@link com.enginertugrul.implant_tracker.model.entity.Admin}
     * constructor.
     *
     * @implSpec Implementations must hash the raw password before any persistence
     *           call and must never store or log the plaintext value.
     *
     * @param adminFormDTO the registration form containing the desired username and
     *                     raw password; must not be {@code null}
     * @throws IllegalArgumentException if the raw password is {@code null}, blank,
     *                                  or shorter than the minimum required length,
     *                                  or if the username fails the validation rules
     *                                  enforced by the {@code Admin} entity
     * @throws com.enginertugrul.implant_tracker.exception.DuplicateAdminException  if an admin account with the same username
     *                                  already exists in the database
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException         if an unexpected infrastructure failure occurs
     *                                  during the operation
     */
    void register(AdminFormDTO adminFormDTO);


    /**
     * Authenticates an admin using the credentials in {@code adminFormDTO} and
     * records the login timestamp on success.
     *
     * <p>The supplied username is normalized (trimmed and lowercased) before the
     * lookup, matching the normalization applied at registration. If the username
     * is not found or the password does not match the stored hash, an
     * {@link com.enginertugrul.implant_tracker.exception.AuthenticationException} is thrown — the same exception type is used
     * for both failure modes intentionally, to prevent username enumeration.
     *
     * <p>On successful authentication the implementation updates the {@code last_login}
     * timestamp for the admin record as part of the same transaction.
     *
     * @param adminFormDTO the login form containing the username and raw password;
     *                     must not be {@code null}
     * @return {@code true} if authentication succeeded; implementations must not
     *         return {@code false} on failure — they must throw instead
     * @throws com.enginertugrul.implant_tracker.exception.AuthenticationException if the username does not exist or the password
     *                                 does not match the stored hash
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure occurs
     *                                 during the operation
     */
    boolean login(AdminFormDTO adminFormDTO);



    /**
     * Returns a list of all registered admin accounts as view projections.
     *
     * <p>Each element in the returned list is an {@link AdminViewDTO} containing
     * only the publicly visible fields: username, creation date, and last login
     * timestamp. Password hashes and internal identifiers are excluded.
     *
     * @return an unmodifiable or independently constructed {@link List} of
     *         {@link AdminViewDTO} instances; never {@code null}, but may be empty
     *         if no admin accounts exist
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure occurs
     *                          while retrieving the records
     */
    List<AdminViewDTO> getAdmins();




    /**
     * Returns the total number of registered admin accounts.
     *
     * <p>This method is primarily used to enforce application-level constraints,
     * such as preventing the deletion of the last remaining admin account.
     *
     * @return the total count of admin accounts; {@code 0} if none exist
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException if an unexpected infrastructure failure occurs
     *                          during the count query
     */
    long getAdminCount();




    /**
     * Permanently deletes the admin account identified by {@code username}.
     *
     * <p>The {@code username} is normalized (trimmed and lowercased) before the
     * lookup, consistent with the normalization applied at registration and login.
     *
     * <p><b>This operation is irreversible.</b> Callers should present a confirmation
     * dialog to the user before invoking this method.
     *
     * @param username the username of the admin account to delete;
     *                 must not be {@code null} or blank
     * @throws IllegalArgumentException if no admin account with the given username
     *                                  exists in the database
     * @throws com.enginertugrul.implant_tracker.exception.ServiceException         if an unexpected infrastructure failure occurs
     *                                  during the operation
     */
    void deleteAdmin(String username);



}
