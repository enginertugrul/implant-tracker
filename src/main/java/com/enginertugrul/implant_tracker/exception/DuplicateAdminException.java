package com.enginertugrul.implant_tracker.exception;


/**
 *<p>Signals a duplicate admin username constraint violation with a fixed, user-facing Turkish message.
 *
 *<p>{@code DuplicateAdminException} is thrown when registration attempts to persist an admin whose username already
 * exists, aligning with service-layer validation and database uniqueness constraints.
 *
 * @implNote The no-arg constructor supplies a fixed Turkish error message to {@link RuntimeException}.
 *
 * @see com.enginertugrul.implant_tracker.service.admin.IAdminService#register(com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO)
 * @see com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl
 * @see RuntimeException
 */
public class DuplicateAdminException extends RuntimeException {


    public DuplicateAdminException() {
        super("Kullanıcı adı zaten mevcut! Lütfen farklı bir kullanıcı adıyla kayıt olunuz.");
    }

}
