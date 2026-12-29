package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.CreateCourtRequestDTO;
import com.reservas.f5_bookings.dto.UpdateCourtRequestDTO;
import com.reservas.f5_bookings.exception.CourtAlreadyExistsException;
import com.reservas.f5_bookings.exception.ResourceNotFoundException;
import com.reservas.f5_bookings.repository.CourtRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourtService {
    private final CourtRepository courtRepository;

    public CourtService(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @Transactional
    public CourtResponseDTO createCourt(CreateCourtRequestDTO req){
        if (courtRepository.existsByName(req.name())) throw new CourtAlreadyExistsException("Court already exists");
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

    @Transactional(readOnly = true)
    public List<CourtResponseDTO> showCourts() {
        return courtRepository.findCourtsByActiveTrue().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourtResponseDTO getCourt(Long id) {
        Court court = courtRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found"));
        return toResponse(court);
    }

    @Transactional
    public void disableCourt(Long id){
        Court deletedCourt = courtRepository.findByIdAndActiveTrue(id).
                orElseThrow(() -> new ResourceNotFoundException("Court not found"));
        deletedCourt.setActive(false);
    }

    @Transactional
    public CourtResponseDTO updateCourt(Long id, UpdateCourtRequestDTO updateDTO){
        Court updatedCourt = courtRepository.findByIdAndActiveTrue(id).
                orElseThrow(() -> new ResourceNotFoundException("Court not found"));
        if (courtRepository.existsByNameAndIdNot(updateDTO.name(), id)) {
            throw new CourtAlreadyExistsException("Name already used by another court");
        }
        updatedCourt.setName(updateDTO.name());
        updatedCourt.setPricePerHour(updateDTO.pricePerHour());
        return toResponse(updatedCourt);
    }
}
