package com.coppel.denuncias.exception;

/** Se lanza cuando no existe el registro solicitado. Se traduce a HTTP 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
