package com.reservas.f5_bookings.controller;

import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.domain.CourtType;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.UpdateCourtRequestDTO;
import com.reservas.f5_bookings.exception.CourtAlreadyExistsException;
import com.reservas.f5_bookings.exception.GlobalExceptionHandler;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.CourtRepository;
import com.reservas.f5_bookings.service.CourtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.reservas.f5_bookings.domain.CourtType.CONCRETE;
import static com.reservas.f5_bookings.domain.CourtType.SYNTHETIC_GRASS;
import static java.util.Optional.empty;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourtController.class)
@Import(GlobalExceptionHandler.class)
class CourtControllerTest {

    @MockitoBean
    private CourtService courtService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCreateCourtSuccess() throws Exception {
        when(courtService.createCourt(any()))
                .thenReturn(new CourtResponseDTO(
                        1L,
                        true,
                        "Central Court",
                        new BigDecimal("5000"),
                        SYNTHETIC_GRASS,
                        true
                ));

        mockMvc.perform(post("/api/courts")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Central Court",
                                  "courtType": "SYNTHETIC_GRASS",
                                  "indoor": true,
                                  "pricePerHour": 5000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Central Court"));
    }

    @Test
    void testCreateCourtFailsOnBadRequest() throws Exception {
        mockMvc.perform(post("/api/courts")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "",
                                  "courtType": "SYNTHETIC_GRASS",
                                  "indoor": true,
                                  "pricePerHour": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testCreateCourtFailsOnInvalidCourt() throws Exception {
        when(courtService.getCourt(99L))
                .thenThrow(new ResourceNotFoundException("Court not found"));

        mockMvc.perform(get("/api/courts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Court not found"));
    }

    @Test
    void testGetCourtsSuccess() throws Exception {
        CourtResponseDTO courtresponse1 = new CourtResponseDTO(
                1L,
                true,
                "Betania",
                BigDecimal.valueOf(5000),
                CONCRETE,
                true
        );
        CourtResponseDTO courtresponse2 = new CourtResponseDTO(
                1L,
                true,
                "Predio",
                BigDecimal.valueOf(7000),
                SYNTHETIC_GRASS,
                true
        );
        List<CourtResponseDTO> courtsResponses = List.of(courtresponse1, courtresponse2);
        when(courtService.showCourts()).thenReturn(courtsResponses);

        mockMvc.perform(get("/api/courts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }

    @Test
    void testGetCourtByIdSuccess() throws Exception {
        when(courtService.getCourt(any()))
                .thenReturn(new CourtResponseDTO(1L, true, "Predio", BigDecimal.valueOf(5000), CONCRETE, true));

        mockMvc.perform(get("/api/courts/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Predio"));
    }

    @Test
    void testGetCourtByIdFailsOnInvalidId() throws Exception {
        when(courtService.getCourt(1L))
                .thenThrow(new ResourceNotFoundException("Court not found"));

        mockMvc.perform(get("/api/courts/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Court not found"));
    }

    @Test
    void testDisableCourtSuccess() throws Exception {
        mockMvc.perform(patch("/api/courts/{id}", 1))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDisableCourtFailsOnInvalidCourt() throws Exception {
        doThrow(new ResourceNotFoundException("Court not found"))
                .when(courtService).disableCourt(anyLong());

        mockMvc.perform(patch("/api/courts/{id}", 1))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Court not found"));
    }

    @Test
    void testUpdateCourtSuccess() throws Exception {
        when(courtService.updateCourt(anyLong(), any()))
                .thenReturn(new CourtResponseDTO(
                        1L,
                        true,
                        "Betania",
                        BigDecimal.valueOf(5000),
                        CONCRETE,
                        true
                ));

        mockMvc.perform(put("/api/courts/{id}", 1 )
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Betania",
                                  "pricePerHour": 5000
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Betania"));
    }

    @Test
    void testUpdateFailsOnCourtNotFound() throws Exception {
        when(courtService.updateCourt(anyLong(), any()))
                .thenThrow(new ResourceNotFoundException("Court not found"));

        mockMvc.perform(put("/api/courts/{id}", 1)
                .contentType("application/json")
                .content("""
                            {
                            "name" : "Predio",
                            "pricePerHour" : 4000
                            }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Court not found"));
    }

    @Test
    void testUpdateFailsOnCourtAlreadyExists() throws Exception {
        when(courtService.updateCourt(anyLong(), any()))
                .thenThrow(new CourtAlreadyExistsException("Name already used by another court"));

        mockMvc.perform(put("/api/courts/{id}", 1)
                        .contentType("application/json")
                        .content("""
                            {
                            "name" : "Predio",
                            "pricePerHour" : 4000
                            }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Name already used by another court"));
    }


}
