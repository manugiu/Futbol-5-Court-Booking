package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.domain.CourtType;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.CreateCourtRequestDTO;
import com.reservas.f5_bookings.dto.UpdateCourtRequestDTO;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.CourtRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourtServiceTest {

    @Mock
    private CourtRepository courtRepository;

    @InjectMocks
    private CourtService courtService;

    @Test
    void shouldCreateCourt() {
        CreateCourtRequestDTO request = new CreateCourtRequestDTO(
                "Central Court",
                CourtType.SYNTHETIC_GRASS,
                true,
                new BigDecimal("5000")
        );
        when(courtRepository.existsByName("Central Court")).thenReturn(false);
        when(courtRepository.save(any(Court.class))).thenAnswer(invocation -> {
            Court court = invocation.getArgument(0);
            court.setId(1L);
            return court;
        });

        CourtResponseDTO response = courtService.createCourt(request);

        assertEquals(1L, response.id());
        assertEquals("Central Court", response.name());
        assertEquals(new BigDecimal("5000"), response.pricePerHour());
        assertEquals(CourtType.SYNTHETIC_GRASS, response.courtType());
        assertTrue(response.active());
        verify(courtRepository).save(any(Court.class));
    }

    @Test
    void shouldRejectDuplicateCourtName() {
        CreateCourtRequestDTO request = new CreateCourtRequestDTO(
                "Central Court",
                CourtType.CONCRETE,
                false,
                new BigDecimal("4000")
        );
        when(courtRepository.existsByName("Central Court")).thenReturn(true);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> courtService.createCourt(request));

        assertEquals("Court already exists", exception.getMessage());
        verify(courtRepository, never()).save(any(Court.class));
    }

    @Test
    void shouldShowOnlyActiveCourts() {
        Court court = Court.builder()
                .id(1L)
                .name("Court One")
                .courtType(CourtType.PARQUET)
                .indoor(true)
                .pricePerHour(new BigDecimal("6000"))
                .active(true)
                .build();
        when(courtRepository.findCourtsByActiveTrue()).thenReturn(List.of(court));

        List<CourtResponseDTO> response = courtService.showCourts();

        assertEquals(1, response.size());
        assertEquals("Court One", response.getFirst().name());
    }

    @Test
    void shouldGetActiveCourtById() {
        Court court = Court.builder()
                .id(7L)
                .name("Court Seven")
                .courtType(CourtType.SYNTHETIC_GRASS)
                .indoor(false)
                .pricePerHour(new BigDecimal("4500"))
                .active(true)
                .build();
        when(courtRepository.findByIdAndActiveTrue(7L)).thenReturn(Optional.of(court));

        CourtResponseDTO response = courtService.getCourt(7L);

        assertEquals(7L, response.id());
        assertEquals("Court Seven", response.name());
    }

    @Test
    void shouldThrowNotFoundWhenCourtDoesNotExist() {
        when(courtRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> courtService.getCourt(99L));

        assertEquals("Court not found", exception.getMessage());
    }

    @Test
    void shouldSoftDeleteCourt() {
        Court court = Court.builder()
                .id(3L)
                .name("Court Three")
                .active(true)
                .build();
        when(courtRepository.findById(3L)).thenReturn(Optional.of(court));

        courtService.disableCourt(3L);

        assertFalse(court.isActive());
    }

    @Test
    void shouldUpdateCourtNameAndPrice() {
        Court court = Court.builder()
                .id(5L)
                .name("Old name")
                .courtType(CourtType.CONCRETE)
                .indoor(false)
                .pricePerHour(new BigDecimal("3000"))
                .active(true)
                .build();
        UpdateCourtRequestDTO request =
                new UpdateCourtRequestDTO("New name", new BigDecimal("5500"));
        when(courtRepository.existsByNameAndIdNot("New name", 5L)).thenReturn(false);
        when(courtRepository.findByIdAndActiveTrue(5L)).thenReturn(Optional.of(court));

        CourtResponseDTO response = courtService.updateCourt(5L, request);

        assertEquals("New name", response.name());
        assertEquals(new BigDecimal("5500"), response.pricePerHour());
        assertEquals("New name", court.getName());
        assertEquals(new BigDecimal("5500"), court.getPricePerHour());
    }

    @Test
    void shouldRejectNameUsedByAnotherCourt() {
        UpdateCourtRequestDTO request =
                new UpdateCourtRequestDTO("Taken name", new BigDecimal("5000"));
        when(courtRepository.existsByNameAndIdNot("Taken name", 5L)).thenReturn(true);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> courtService.updateCourt(5L, request));

        assertEquals("Name already used by another court", exception.getMessage());
        verify(courtRepository, never()).findByIdAndActiveTrue(5L);
    }

}
