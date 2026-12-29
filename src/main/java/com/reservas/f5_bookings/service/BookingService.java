package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.BookingResponseDTO;
import com.reservas.f5_bookings.dto.CreateBookingRequestDTO;
import com.reservas.f5_bookings.exception.CourtAlreadyBookedException;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.BookingRepository;
import com.reservas.f5_bookings.repository.CourtRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.reservas.f5_bookings.domain.BookingStatus.CANCELLED;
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
        if (bookingRequestDTO.endTime().isBefore(bookingRequestDTO.startTime()) ||
            bookingRequestDTO.endTime().isEqual(bookingRequestDTO.startTime()) ||
            bookingRequestDTO.startTime().isBefore(LocalDateTime.now().plusHours(1L))){
            throw new IllegalArgumentException("Invalid time");
        }
        Court bookingCourt = courtRepository.findByIdAndActiveTrue(bookingRequestDTO.courtId())
                .orElseThrow(() -> new ResourceNotFoundException("Court not found"));

        if (bookingRepository.existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
                bookingRequestDTO.courtId(), CONFIRMED, bookingRequestDTO.startTime(), bookingRequestDTO.endTime()
        )) throw new CourtAlreadyBookedException("Court already booked");

        Booking booking = Booking.builder().startTime(bookingRequestDTO.startTime())
                    .bookingStatus(CONFIRMED)
                    .endTime(bookingRequestDTO.endTime())
                    .clientName(bookingRequestDTO.clientName())
                    .phone(bookingRequestDTO.phone())
                    .court(bookingCourt)
                    .build();
        return toResponse(bookingRepository.save(booking));
    }

    private BookingResponseDTO toResponse(Booking booking) {
        return new BookingResponseDTO(booking.getId(), booking.getCourt().getId(), booking.getCourt().getName(), booking.getClientName(),
                booking.getPhone(), booking.getStartTime(), booking.getEndTime(), booking.getBookingStatus());
    }

    public List<BookingResponseDTO> getBookings(Long courtId, LocalDate bookingDate) {
        LocalDateTime start = (bookingDate != null) ? bookingDate.atStartOfDay() : null;
        LocalDateTime end = (bookingDate != null) ? bookingDate.plusDays(1).atStartOfDay() : null;
        return bookingRepository.findBookingByCourt_IdAndStartTimeBetween(courtId, start, end)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking bookingToCancel = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        bookingToCancel.setBookingStatus(CANCELLED);
    }
}
