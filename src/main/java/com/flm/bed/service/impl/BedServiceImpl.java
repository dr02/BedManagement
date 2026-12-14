package com.flm.bed.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flm.bed.builder.BedBuilder;
import com.flm.bed.builder.BedDTOBuilder;
import com.flm.bed.dao.BedRepository;
import com.flm.bed.dao.RoomRepository;
import com.flm.bed.dto.BedDetailsResponseDTO;
import com.flm.bed.dto.BedRequestDTO;
import com.flm.bed.exception.BedNotFoundException;
import com.flm.bed.exception.BedUnavailableException;
import com.flm.bed.exception.RoomNotFoundException;
import com.flm.bed.model.Bed;
import com.flm.bed.model.Room;
import com.flm.bed.service.BedService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BedServiceImpl implements BedService {

	private final BedRepository bedRepository;
	private final RoomRepository roomRepository;

	@Override
	@Transactional
	public BedDetailsResponseDTO addBedInRoom(BedRequestDTO bedRequestDTO) {
		Room room = findRoomByRoomNumber(bedRequestDTO.getRoomNumber());
		List<Bed> listOfBeds = room.getListOfBeds();
		
		boolean bedNumberExists = listOfBeds.stream().anyMatch((bed) -> bed.getBedNumber() == bedRequestDTO.getBedNumber());
		if(bedNumberExists) throw new IllegalArgumentException("Bed Number "+bedRequestDTO.getBedNumber()+" already exists in room number "+bedRequestDTO.getRoomNumber());
		
		if(!(listOfBeds.isEmpty() || listOfBeds.size() < room.getRoomCapacity())) throw new IllegalStateException("Cannot add Bed into Room Number "+bedRequestDTO.getRoomNumber()+" as the room is full.");
		
		Bed bed = BedBuilder.buildBed(bedRequestDTO, room);
		Bed addedBed = bedRepository.save(bed);
		return BedDTOBuilder.buildBedDetailsResponseDTOFromBed(addedBed);
	}

	@Override
	@Transactional
	public BedDetailsResponseDTO updateBedInRoom(long roomNumber, long bedNumber, BedRequestDTO bedRequestDTO) {
		Room room = findRoomByRoomNumber(roomNumber);
		Bed bed = findBedByBedNumber(bedNumber, room);
		bed.setIsOccupied(!bed.getIsOccupied());
		bed.setRoom(room);
		Bed updatedBed = bedRepository.save(bed);
		return BedDTOBuilder.buildBedDetailsResponseDTOFromBed(updatedBed);
	}
	
	@Override
	@Transactional
	public String removeBed(long roomNumber, long bedNumber) {
		Room room = findRoomByRoomNumber(roomNumber);
		Bed bed = findBedByBedNumber(bedNumber, room);
		bedRepository.delete(bed);
		return "Success";
	}
	
	@Override
	public Page<BedDetailsResponseDTO> getAllBeds(Pageable pageable) {
		Page<Bed> allBeds = bedRepository.findAll(pageable);
		return allBeds.map(BedDTOBuilder::buildBedDetailsResponseDTOFromBed);
	}
	
	@Override
	@Transactional(readOnly = true)
	public Page<BedDetailsResponseDTO> getVacantBedsByRoomNumber(long roomNumber, Pageable pageable) {
		findRoomByRoomNumber(roomNumber);
		
		Page<Bed> vacantBeds = bedRepository.findByRoom_RoomNumberAndIsOccupiedFalse(roomNumber, pageable);
		
		if(vacantBeds.isEmpty()) throw new BedUnavailableException("No vacant beds available in room number "+roomNumber);
		
		return vacantBeds.map(BedDTOBuilder::buildBedDetailsResponseDTOFromBed);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<BedDetailsResponseDTO> getBedsByRoomId(long roomNumber, Pageable pageable) {
		findRoomByRoomNumber(roomNumber);
		Page<Bed> beds = bedRepository.findByRoomRoomNumber(roomNumber, pageable);
		
		if(beds.isEmpty()) throw new BedNotFoundException("No beds found for room number: "+roomNumber);
		
		return beds.map(BedDTOBuilder::buildBedDetailsResponseDTOFromBed);
	}
	
	private Room findRoomByRoomNumber(Long roomNumber) {
		return roomRepository.findById(roomNumber).orElseThrow(() -> new RoomNotFoundException("Room Number "+roomNumber+" doesn't exist."));
	}
	
	private Bed findBedByBedNumber(long bedNumber, Room room) {
		return bedRepository.findByBedNumberAndRoom(bedNumber, room).orElseThrow(() -> new BedNotFoundException("Bed Not Found with BedNumber: "+bedNumber+" in Room Number: "+room.getRoomNumber()));
	}
}
