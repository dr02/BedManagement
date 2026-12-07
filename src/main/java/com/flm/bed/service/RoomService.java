package com.flm.bed.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.flm.bed.dto.RoomRequestDTO;
import com.flm.bed.dto.RoomResponseDTO;

public interface RoomService {
	RoomResponseDTO addRoom(RoomRequestDTO roomRequestDTO);
	RoomResponseDTO updateRoom(long roomNumber, RoomRequestDTO roomRequestDTO);
	Boolean removeRoom(long roomNumber);
	Page<RoomResponseDTO> getAllRooms(Pageable pageable);
}
