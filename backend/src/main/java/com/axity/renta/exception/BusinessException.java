package com.axity.renta.exception;

/** Se lanza cuando se viola una regla de negocio (HTTP 422). */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
