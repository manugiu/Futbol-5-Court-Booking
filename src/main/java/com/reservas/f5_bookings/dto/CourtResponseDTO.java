package com.reservas.f5_bookings.dto;

import com.reservas.f5_bookings.domain.CourtType;

import java.math.BigDecimal;

public record CourtResponseDTO(
        Long id,
        boolean active,
        String name,
        BigDecimal pricePerHour,
        CourtType courtType,
        boolean indoor
) {
}
