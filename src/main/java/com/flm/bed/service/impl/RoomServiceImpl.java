package com.flm.bed.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flm.bed.builder.RoomBuilder;
import com.flm.bed.builder.RoomDTOBuilder;
import com.flm.bed.dao.RoomRepository;
import com.flm.bed.dto.RoomRequestDTO;
import com.flm.bed.dto.RoomResponseDTO;
import com.flm.bed.exception.RoomNotFoundException;
import com.flm.bed.model.Bed;
import com.flm.bed.model.Room;
import com.flm.bed.service.RoomService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService{
	private final RoomRepository roomRepository;
	
	@Override
	public RoomResponseDTO addRoom(RoomRequestDTO roomRequestDTO) {
		log.debug("Adding new room {}", roomRequestDTO);
		Room room = RoomBuilder.buildRoomFromRoomDto(roomRequestDTO);
		
		if(room.getListOfBeds() != null) {
			for(Bed bed: room.getListOfBeds()) {
				bed.setRoom(room);
			}
			log.debug("Added beds to the room {}", room.getRoomNumber());
		}
		
		Room savedRoom = roomRepository.save(room);
		log.info("New room added");
		return RoomDTOBuilder.buildRoomResponseDTOFromRoom(savedRoom);
	}

	@Override
	@Transactional
	public RoomResponseDTO updateRoom(long roomNumber, RoomRequestDTO roomRequestDTO) {
		log.debug("Updating existing room {}", roomNumber);
		log.debug("Received request data for update {}", roomRequestDTO);
		
		Room room = findRoomByRoomNumber(roomNumber);
		
		long currentBedCount = room.getRoomCapacity();
		long requestBedCount = roomRequestDTO.getRoomCapacity();
		
		if(requestBedCount < currentBedCount) throw new IllegalArgumentException("Cannot reduce room capacity to "+requestBedCount+" as room currently has "+currentBedCount+" beds.");
		
		room.setRoomCapacity(roomRequestDTO.getRoomCapacity());
		room.setRoomType(roomRequestDTO.getRoomType());
		
		roomRepository.save(room);
		log.info("Room {} is updated successfully", roomNumber);
		return RoomDTOBuilder.buildRoomResponseDTOFromRoom(room);
	}
	
	@Override
	@Transactional
	public Boolean removeRoom(long roomNumber) {
		log.debug("Deleting room {}", roomNumber);
		Room room = findRoomByRoomNumber(roomNumber);
		roomRepository.delete(room);
		log.info("Room {} is deleted", roomNumber);
		return true;
	}
	
	@Override
	public Page<RoomResponseDTO> getAllRooms(Pageable pageable) {
		log.debug("getAllRooms method starting");
		log.debug("Pageable {}", pageable);
		Page<Room> allRooms = roomRepository.findAll(pageable);
		if(allRooms.isEmpty()) {
			log.debug("rooms data is empty");
			return Page.empty();
		}
		log.debug("Rooms {}", allRooms);
		return allRooms.map(RoomDTOBuilder::buildRoomResponseDTOFromRoom);
	}

	private Room findRoomByRoomNumber(long roomNumber) {
		return roomRepository.findById(roomNumber).orElseThrow(() -> new RoomNotFoundException("Room Not Found with Room Number: "+roomNumber));
	}
}
