package com.reservas.f5_bookings.controller;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.BookingStatus;
import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.BookingResponseDTO;
import com.reservas.f5_bookings.exception.CourtAlreadyBookedException;
import com.reservas.f5_bookings.exception.GlobalExceptionHandler;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.service.BookingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
@Import(GlobalExceptionHandler.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    BookingService bookingService;

    @Test
    public void testCreateBookingSuccess() throws Exception {
        when(bookingService.createBooking(any()))
                .thenReturn(new BookingResponseDTO(
                        1L,
                        1L,
                        "Betania",
                        "Enzo",
                        "123",
                        LocalDateTime.now().plusHours(2),
                        LocalDateTime.now().plusHours(3),
                        BookingStatus.CONFIRMED
                ));

        mockMvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(
                        """
                        {
                            "courtId" : 1,
                            "clientName" : "Enzo",
                            "phone" : "123",
                            "startTime" : "2037-12-09T15:00:00",
                            "endTime" : "2037-12-09T16:00:00"
                        }
                        """
                ))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void testCreateBookingFailsOnAlreadyBooked() throws Exception {
        when(bookingService.createBooking(any()))
                .thenThrow(new CourtAlreadyBookedException("Court already booked"));

        mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(
                                """
                                {
                                    "courtId" : 1,
                                    "clientName" : "Enzo",
                                    "phone" : "123",
                                    "startTime" : "2037-12-09T15:00:00",
                                    "endTime" : "2037-12-09T16:00:00"
                                }
                                """
                        ))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

    }

    @Test
    public void testCreateBookingFailsOnBadRequest() throws Exception {
        mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(
                                """
                                {
                                    "courtId" : ,
                                    "clientName" : "Enzo",
                                    "phone" : "123",
                                    "startTime" : "2037-12-09T15:00:00",
                                    "endTime" : "2037-12-09T16:00:00"
                                }
                                """
                        ))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testCancelBookingSuccess() throws Exception {
        mockMvc.perform(patch("/api/bookings/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testCancelBookingFailsOnBookingNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Booking not found")).when(bookingService).cancelBooking(anyLong());

        mockMvc.perform(patch("/api/bookings/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Booking not found"));
    }

}