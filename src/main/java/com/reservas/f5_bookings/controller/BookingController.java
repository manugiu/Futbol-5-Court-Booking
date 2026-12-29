package com.reservas.f5_bookings.controller;

import com.reservas.f5_bookings.dto.BookingResponseDTO;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.CreateBookingRequestDTO;
import com.reservas.f5_bookings.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping()
    public ResponseEntity<BookingResponseDTO> createBooking(@Valid @RequestBody CreateBookingRequestDTO requestDTO){
        BookingResponseDTO responseDTO = bookingService.createBooking(requestDTO);
        URI location = fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDTO.id())
                .toUri();
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponseDTO>> getBookings(
            @RequestParam(required = false) Long courtId,
            @RequestParam(required = false) LocalDate bookingDate
            ){
    return ResponseEntity.ok(bookingService.getBookings(courtId, bookingDate));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Object> cancelBooking(@PathVariable Long id){
        bookingService.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }
}
