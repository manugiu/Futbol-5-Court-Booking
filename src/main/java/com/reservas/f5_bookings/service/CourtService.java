package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.CreateCourtRequestDTO;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.CourtRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourtService {
    private final CourtRepository courtRepository;

    public CourtService(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    public CourtResponseDTO createCourt(CreateCourtRequestDTO req){
        if (courtRepository.existsByName(req.name())) throw new IllegalArgumentException("Court already exists");
        Court court = Court.builder().name(req.name())
                .indoor(req.indoor())
                .pricePerHour(req.pricePerHour())
                .courtType(req.courtType())
                .build();
        return toResponse(courtRepository.save(court));
    }

    private CourtResponseDTO toResponse(Court newCourt) {
        return new CourtResponseDTO(newCourt.getId(), newCourt.isActive(), newCourt.getName(),
                newCourt.getPricePerHour(), newCourt.getCourtType(),newCourt.isIndoor());
    }

    public List<CourtResponseDTO> showCourts() {
        return courtRepository.findCourtsByActiveTrue().stream().map(this::toResponse).toList();
    }

    public CourtResponseDTO getCourt(Long id) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found"));
        return toResponse(court);
    }

    public void deleteCourt(Long id){
        Court deletedCourt = courtRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Court not found"));
        deletedCourt.setActive(false);
        courtRepository.save(deletedCourt);
    }
}
