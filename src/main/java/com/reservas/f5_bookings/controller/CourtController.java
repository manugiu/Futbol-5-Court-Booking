package com.reservas.f5_bookings.controller;

import com.reservas.f5_bookings.domain.Court;
import com.reservas.f5_bookings.dto.CourtResponseDTO;
import com.reservas.f5_bookings.dto.CreateCourtRequestDTO;
import com.reservas.f5_bookings.dto.UpdateCourtRequestDTO;
import com.reservas.f5_bookings.service.CourtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/courts")
public class CourtController {

    private final CourtService courtService;

    public CourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @PostMapping
    public ResponseEntity<CourtResponseDTO> createCourt (@Valid @RequestBody CreateCourtRequestDTO courtDTO,
                                                         UriComponentsBuilder uriComponentsBuilder){
        CourtResponseDTO courtResponseDTO = courtService.createCourt(courtDTO);
        URI location = uriComponentsBuilder
                .path("/{id}")
                .buildAndExpand(courtResponseDTO.id())
                .toUri();
        return ResponseEntity.created(location).body(courtResponseDTO);
    }

    @GetMapping
    public ResponseEntity<List<CourtResponseDTO>> getAllCourts(){
        return ResponseEntity.ok(courtService.showCourts());
    }

    @GetMapping("/{id}")
    public CourtResponseDTO getCourt(@PathVariable Long id){
        return courtService.getCourt(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteCourt(@PathVariable Long id){
        courtService.deleteCourt(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourtResponseDTO> updateCourt(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateCourtRequestDTO courtRequestDTO,
                                                             UriComponentsBuilder uriComponentsBuilder){
        CourtResponseDTO courtResponseDto = courtService.updateCourt(id, courtRequestDTO);
        return ResponseEntity.ok().body(courtResponseDto);
    }



}
