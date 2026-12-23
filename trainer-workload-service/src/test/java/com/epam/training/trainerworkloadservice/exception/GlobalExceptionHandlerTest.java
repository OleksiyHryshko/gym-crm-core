package com.epam.training.trainerworkloadservice.exception;

import com.epam.training.trainerworkloadservice.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_Returns404WithTransactionId() {
        MDC.put("transactionId", "tx-404");
        try {
            ResponseEntity<ErrorResponse> response =
                    handler.handleNotFound(new NoSuchElementException("Not found"));

            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(404, response.getBody().status());
            assertEquals("tx-404", response.getBody().transactionId());
        } finally {
            MDC.clear();
        }
    }

    @Test
    void handleBadRequest_Returns400() {
        ResponseEntity<ErrorResponse> response =
                handler.handleBadRequest(new IllegalArgumentException("Bad input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().status());
    }

    @Test
    void handleGeneric_Returns500() {
        ResponseEntity<ErrorResponse> response =
                handler.handleGeneric(new RuntimeException("Boom"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(500, response.getBody().status());
    }
}