package com.flm.bed.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.flm.bed.dto.BedDetailsResponseDTO;
import com.flm.bed.dto.BedRequestDTO;

public interface BedService {
	BedDetailsResponseDTO addBedInRoom(BedRequestDTO bedRequestDTO);
	BedDetailsResponseDTO updateBedInRoom(long roomNumber, long bedNumber, BedRequestDTO bedRequestDTO);
	String removeBed(long roomNumber, long bedNumber);
	Page<BedDetailsResponseDTO> getAllBeds(Pageable pageable);
	Page<BedDetailsResponseDTO> getVacantBedsByRoomNumber(long roomNumber, Pageable pageable);
	Page<BedDetailsResponseDTO> getBedsByRoomId(long roomNumber, Pageable pageable);
}
