package com.reservas.f5_bookings.controller;

import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.exception.GlobalExceptionHandler;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.service.CourtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static com.reservas.f5_bookings.domain.CourtType.SYNTHETIC_GRASS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourtController.class)
@Import(GlobalExceptionHandler.class)
class CourtControllerTest {

    @MockitoBean
    private CourtService courtService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateCourtAndReturn201() throws Exception {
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
    void shouldReturn400ForInvalidCourt() throws Exception {
        mockMvc.perform(post("/api/courts")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "",
                                  "courtType": "SYNTHETIC_GRASS",
                                  "indoor": true,
                                  "pricePerHour": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenCourtDoesNotExist() throws Exception {
        when(courtService.getCourt(99L))
                .thenThrow(new ResourceNotFoundException("Court not found"));

        mockMvc.perform(get("/api/courts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Court not found"));
    }

}
