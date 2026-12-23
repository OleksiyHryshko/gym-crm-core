package com.epam.training.trainerworkloadservice.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
        int status,
        String error,
        String message,
        String transactionId,
        LocalDateTime timestamp
) {}