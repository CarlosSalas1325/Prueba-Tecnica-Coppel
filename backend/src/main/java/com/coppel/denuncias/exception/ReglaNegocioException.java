package com.coppel.denuncias.exception;

/** Se lanza cuando la peticion es valida pero rompe una regla de negocio. HTTP 400. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
