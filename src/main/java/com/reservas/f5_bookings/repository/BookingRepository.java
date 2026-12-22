package com.reservas.f5_bookings.repository;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.BookingStatus;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByCourt_Id(@NotNull Long id);

    boolean existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
            Long id, BookingStatus bookingStatus, LocalDateTime bookingStart, LocalDateTime bookingEnd );

}
