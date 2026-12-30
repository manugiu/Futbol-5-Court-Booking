package com.reservas.f5_bookings.repository;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.BookingStatus;
import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.domain.CourtType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testExistsByCourtIdAndStatusReturnsTrue(){
        Court court = Court.builder()
                .name("Predio")
                .courtType(CourtType.CONCRETE)
                .indoor(true)
                .pricePerHour(BigDecimal.valueOf(4000))
                .active(true)
                .build();
        entityManager.persist(court);

        Booking booking = Booking.builder()
                        .court(court)
                        .clientName("Enzo")
                        .phone("123")
                        .startTime(LocalDateTime.now().plusHours(2))
                        .endTime(LocalDateTime.now().plusHours(3))
                        .bookingStatus(BookingStatus.CONFIRMED)
                        .build();
        entityManager.persist(booking);

        entityManager.flush();

        boolean exists = bookingRepository.existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
                court.getId(),
                booking.getBookingStatus(),
                booking.getStartTime().plusMinutes(30),
                booking.getEndTime().plusMinutes(30)
        );

        assertTrue(exists);
    }


}