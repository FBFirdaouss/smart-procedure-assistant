package com.company.smartprocedure.exception;

import org.springframework.http.HttpStatus;

/** Règle métier violée (validation, droits...) : statut HTTP porté par l'exception. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
