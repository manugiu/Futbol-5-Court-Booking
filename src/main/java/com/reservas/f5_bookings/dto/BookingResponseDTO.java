package com.reservas.f5_bookings.dto;

import com.reservas.f5_bookings.domain.BookingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record BookingResponseDTO(
        Long id,
        Long courtId,
        String courtName,
        String clientName,
        String phone,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BookingStatus bookingStatus
) {
}
