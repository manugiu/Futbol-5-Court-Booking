package com.reservas.f5_bookings.exception;

import java.time.Instant;

public record ErrorResponseDTO(
    Instant timestamp,
    int status,
    String error,
    Object message,
    String path
){
    public ErrorResponseDTO(int status, String error, Object message, String path){
        this(Instant.now(), status, error, message, path);
    }
}


