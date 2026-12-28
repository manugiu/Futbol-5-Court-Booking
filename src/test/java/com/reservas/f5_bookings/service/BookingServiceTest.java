package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.BookingStatus;
import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.domain.CourtType;
import com.reservas.f5_bookings.dto.BookingResponseDTO;
import com.reservas.f5_bookings.dto.CreateBookingRequestDTO;
import com.reservas.f5_bookings.exception.CourtAlreadyBookedException;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.BookingRepository;
import com.reservas.f5_bookings.repository.CourtRepository;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    CourtRepository courtRepository;

    @Mock
    BookingRepository bookingRepository;

    Court mockCourt;

    Booking booking1;

    Booking booking2;

    @InjectMocks
    BookingService bookingService;

    @Captor
    ArgumentCaptor<LocalDateTime> dateTimeArgumentCaptor;

    private CreateBookingRequestDTO correctBookingRequestDTO;

    @BeforeEach
    void setUp() {
        correctBookingRequestDTO = new CreateBookingRequestDTO(
                1L,
                "Enzo",
                "123456",
                LocalDateTime.of(2027, 9, 12, 18, 0),
                LocalDateTime.of(2027, 9, 12, 19, 0)
        );

        mockCourt = new Court(
                1L,
                "Predio",
                CourtType.SYNTHETIC_GRASS,
                false,
                BigDecimal.valueOf(10000),
                true
        );
        booking1 = new Booking(
                1L,
                mockCourt,
                "Enzo",
                "123",
                LocalDateTime.of(2027, 9, 12, 13, 0),
                LocalDateTime.of(2027, 9, 12, 22, 0),
                BookingStatus.CONFIRMED
        );
        booking2 = new Booking(
                1L,
                mockCourt,
                "Manu",
                "1234",
                LocalDateTime.of(2027, 8, 12, 13, 0),
                LocalDateTime.of(2027, 8, 12, 22, 0),
                BookingStatus.CONFIRMED
        );

    }

    @Test
    public void testCreateBookingSuccess() {
        when(courtRepository.findByIdAndActiveTrue(correctBookingRequestDTO.courtId()))
                .thenReturn(Optional.of(mockCourt));
        when(bookingRepository.existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
                correctBookingRequestDTO.courtId(), BookingStatus.CONFIRMED, correctBookingRequestDTO.startTime(),
                correctBookingRequestDTO.endTime()))
                .thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(1L);
            return booking;
        });
        BookingResponseDTO responseDTO = bookingService.createBooking(correctBookingRequestDTO);

        assertEquals(responseDTO.id(), 1L);
        assertEquals(responseDTO.bookingStatus(), BookingStatus.CONFIRMED);
        assertEquals(responseDTO.clientName(), "Enzo");
    }


    @Test
    public void testCreateBookingFailsOnInvalidDates() {
        CreateBookingRequestDTO invalidBookingRequestDTO = new CreateBookingRequestDTO(
                1L,
                "Enzo",
                "123456",
                LocalDateTime.of(2027, 9, 12, 19, 0),
                LocalDateTime.of(2027, 9, 12, 18, 0)
        );

        assertThrows(IllegalArgumentException.class, () -> {
                    bookingService.createBooking(invalidBookingRequestDTO);
                }
        );
    }

    @Test
    public void testCreateBookingFailsOnInvalidCourt() {
        when(courtRepository.findByIdAndActiveTrue(correctBookingRequestDTO.courtId()))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
                    bookingService.createBooking(correctBookingRequestDTO);
                }
        );

    }

    @Test
    public void testCreateBookingFailsOnAlreadyBookedCourt() {
        when(courtRepository.findByIdAndActiveTrue(correctBookingRequestDTO.courtId()))
                .thenReturn(Optional.of(mockCourt));
        when(bookingRepository.existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
                correctBookingRequestDTO.courtId(), BookingStatus.CONFIRMED, correctBookingRequestDTO.startTime(),
                correctBookingRequestDTO.endTime()))
                .thenReturn(true);

        assertThrows(CourtAlreadyBookedException.class, () -> {
                    bookingService.createBooking(correctBookingRequestDTO);
                }
        );
    }

    @Test
    public void testGetBookingsWithNoDateSuccess() {
        List<Booking> mockBookings = List.of(booking1, booking2);
        when(bookingRepository.findBookingByCourt_IdAndStartTimeBetween(eq(mockCourt.getId()), any(), any()))
                .thenReturn(mockBookings);
        List<BookingResponseDTO> resultBookings = bookingService.getBookings(mockCourt.getId(), null);

        assertEquals(2, resultBookings.size());
    }

    @Test
    public void testGetBookingsWithDateSuccess() {
        LocalDate mockStartDay = LocalDate.of(2026, 9, 12);
        LocalDate mockEndDay = LocalDate.of(2026, 9, 13);

        bookingService.getBookings(1L, mockStartDay);
        verify(bookingRepository).findBookingByCourt_IdAndStartTimeBetween(eq(1L), dateTimeArgumentCaptor.capture(),
                dateTimeArgumentCaptor.capture());

        List<LocalDateTime> capturedDates = dateTimeArgumentCaptor.getAllValues();

        assertEquals(mockStartDay.atStartOfDay(), capturedDates.get(0));
    }
}