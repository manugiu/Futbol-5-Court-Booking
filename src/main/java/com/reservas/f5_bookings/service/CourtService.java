package com.reservas.f5_bookings.service;

import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.CreateCourtRequestDTO;
import com.reservas.f5_bookings.repository.CourtRepository;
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
        return courtRepository.findAll().stream().map(this::toResponse).toList();
    }
}
