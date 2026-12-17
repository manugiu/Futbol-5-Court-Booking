package com.reservas.f5_bookings.repository;

import com.reservas.f5_bookings.domain.Court;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourtRepository extends JpaRepository<Court, Long> {
    Boolean existsByName(String name);

    List<Court> findCourtsByActiveTrue();
}
