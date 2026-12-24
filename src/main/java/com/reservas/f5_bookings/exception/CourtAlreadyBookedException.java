package com.reservas.f5_bookings.exception;

public class CourtAlreadyBookedException extends RuntimeException{
    public CourtAlreadyBookedException(String message) { super(message); }
}
