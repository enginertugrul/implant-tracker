package com.enginertugrul.implant_tracker.exception;


/**
 * <p>Service-layer runtime exception that wraps operational failures with a user-facing Turkish message or a propagated cause.
 *
 * <p>{@code ServiceException} standardizes error reporting from service implementations by either appending a fixed
 * Turkish advisory sentence to a provided message or by delegating to the cause-based {@link RuntimeException}
 * constructors.
 *
 * <p>Use this type when a service operation fails in a predictable, recoverable way for the UI, while preserving the
 * original cause where available.
 *
 * @see RuntimeException
 */
public class ServiceException extends RuntimeException {



    public ServiceException(String message) {
        super(message + " teknik bir problem meydana geldi. Tekrar etmesi halinde yazılım sağlayıcınıza danışınız.");
    }

    public ServiceException(String message, Exception cause) {
        super(message, cause);
    }

    public ServiceException(Throwable cause) {
        super(cause);
    }
}
