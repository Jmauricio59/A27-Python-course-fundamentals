package com.axity.renta.exception;

/** Credenciales incorrectas en el login (HTTP 401). */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Usuario o contraseña incorrectos");
    }
}
