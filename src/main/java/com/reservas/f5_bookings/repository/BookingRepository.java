package com.reservas.f5_bookings.repository;

import com.reservas.f5_bookings.domain.Booking;
import com.reservas.f5_bookings.domain.BookingStatus;
import com.reservas.f5_bookings.dto.BookingResponseDTO;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByCourt_IdAndBookingStatusAndEndTimeAfterAndStartTimeBefore(
            Long id, BookingStatus bookingStatus, LocalDateTime bookingStart, LocalDateTime bookingEnd );

    @Query("SELECT b FROM Booking b WHERE (:courtId IS NULL OR b.court.id = :courtId) AND (:start IS NULL OR b.startTime\n" +
            "         >= :start) AND (:end IS NULL OR b.startTime < :end)")
    List<Booking> findBookingByCourt_IdAndStartTimeBetween(@Param("courtId") Long courtId,
                                                           @Param("start") LocalDateTime start,
                                                           @Param("end") LocalDateTime end);
}


