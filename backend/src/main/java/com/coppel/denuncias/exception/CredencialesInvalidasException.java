package com.coppel.denuncias.exception;

/** Login o seguimiento con credenciales incorrectas. HTTP 401. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
