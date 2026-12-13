package com.company.smartprocedure.controller;

import com.company.smartprocedure.exception.BusinessException;
import com.company.smartprocedure.exception.GlobalExceptionHandler;
import com.company.smartprocedure.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFoundReturns404() {
        var response = handler.notFound(new ResourceNotFoundException("Document introuvable : x"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Document introuvable : x", response.getBody().get("error"));
    }

    @Test
    void businessReturnsItsStatus() {
        var response = handler.business(new BusinessException("Interdit", HttpStatus.FORBIDDEN));
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
