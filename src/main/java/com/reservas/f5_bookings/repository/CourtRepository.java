package com.reservas.f5_bookings.repository;

import com.reservas.f5_bookings.domain.Court;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourtRepository extends JpaRepository<Court, Long> {
    Boolean existsByName(String name);

    List<Court> findCourtsByActiveTrue();

    Optional<Court> findByIdAndActiveTrue(Long id);

    Boolean existsByNameAndIdNot(String name, Long id);

}
