package com.reservas.f5_bookings.dto;

import com.reservas.f5_bookings.domain.CourtType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateCourtRequestDTO(
        @NotBlank
        String name,

        @Positive
        @NotNull
        BigDecimal pricePerHour
) {
}
