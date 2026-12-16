package com.reservas.f5_bookings.dto;

import com.reservas.f5_bookings.domain.CourtType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateCourtRequestDTO(
        @NotBlank
        String name,

        @NotNull
        CourtType courtType,

        boolean indoor,

        @NotNull
        @Positive
        BigDecimal pricePerHour
){

}