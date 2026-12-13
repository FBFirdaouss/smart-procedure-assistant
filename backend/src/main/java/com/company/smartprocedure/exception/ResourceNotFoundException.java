package com.company.smartprocedure.exception;

/** Ressource introuvable (document, conversation...) : HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
