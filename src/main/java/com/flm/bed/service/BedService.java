package com.flm.bed.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.flm.bed.dto.BedDetailsResponseDTO;
import com.flm.bed.dto.BedRequestDTO;

public interface BedService {
	BedDetailsResponseDTO addBedInRoom(BedRequestDTO bedRequestDTO);
	BedDetailsResponseDTO updateBedInRoom(long roomNumber, long bedNumber, BedRequestDTO bedRequestDTO);
	String removeBed(long roomNumber, long bedNumber);
	Page<BedDetailsResponseDTO> getAllBeds(Pageable pageable);
	List<BedDetailsResponseDTO> getVacantBedsByRoomNumber(long roomNumber);
	List<BedDetailsResponseDTO> getBedsByRoomId(long roomNumber);
}
