package com.reservas.f5_bookings.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateBookingRequestDTO(
        @NotNull
        Long courtId,

        @NotBlank
        String clientName,

        @NotBlank
        String phone,

        @NotNull
        @Future
        LocalDateTime startTime,

        @NotNull
        @Future
        LocalDateTime endTime
) {


}
