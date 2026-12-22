package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.BookingStatus;
import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.BookingResponseDTO;
import com.reservas.f5_bookings.dto.CreateBookingRequestDTO;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.BookingRepository;
import com.reservas.f5_bookings.repository.CourtRepository;
import org.springframework.stereotype.Service;

import static com.reservas.f5_bookings.domain.BookingStatus.CONFIRMED;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;

    public BookingService(BookingRepository bookingRepository, CourtRepository courtRepository){
        this.bookingRepository = bookingRepository;
        this.courtRepository = courtRepository;
    }

    public BookingResponseDTO createBooking(CreateBookingRequestDTO bookingRequestDTO){
        Court bookingCourt = courtRepository.findByIdAndActiveTrue(bookingRequestDTO.courtId())
                .orElseThrow(() -> new ResourceNotFoundException("Court not found"));

        if (bookingRepository.existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
                bookingRequestDTO.courtId(), CONFIRMED, bookingRequestDTO.startTime(), bookingRequestDTO.endTime()
        )) throw new IllegalArgumentException("Court already booked");

        Booking booking = Booking.builder().startTime(bookingRequestDTO.startTime())
                    .bookingStatus(CONFIRMED)
                    .endTime(bookingRequestDTO.endTime())
                    .clientName(bookingRequestDTO.clientName())
                    .phone(bookingRequestDTO.phone())
                    .court(bookingCourt)
                    .build();
        return toResponse(bookingRepository.save(booking), bookingCourt);
    }

    private BookingResponseDTO toResponse(Booking booking, Court court) {
        return new BookingResponseDTO(booking.getId(), court.getName(), booking.getClientName(),
                booking.getPhone(), booking.getStartTime(), booking.getEndTime(), booking.getBookingStatus());
    }

}
