package com.enginertugrul.implant_tracker.exception;


/**
 *<p>Signals authentication failure with a fixed, user-facing Turkish message.
 *
 *<p>{@code AuthenticationException} is thrown when supplied credentials are invalid and the caller should not learn
 * whether the username or password was incorrect.
 *
 * @see com.enginertugrul.implant_tracker.service.admin.IAdminService#login(com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO)
 * @see com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl
 * @see RuntimeException
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException() {
        super("Kullanıcı adı veya şifre hatalı . Giriş bilgilerinizi kontrol ederek tekrar deneyiniz.");
    }

}
