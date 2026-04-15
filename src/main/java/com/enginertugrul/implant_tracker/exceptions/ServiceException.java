package com.enginertugrul.implant_tracker.exceptions;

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
