package com.flm.bed.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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
	public BedDetailsResponseDTO addBedInRoom(BedRequestDTO bedRequestDTO) {
		Room room = findRoomByRoomNumber(bedRequestDTO.getRoomNumber());
		List<Bed> listOfBeds = room.getListOfBeds();
		
		if(!(listOfBeds.isEmpty() || listOfBeds.size() < room.getRoomCapacity())) throw new IllegalStateException("Cannot add Bed into Room Number "+bedRequestDTO.getRoomNumber()+" as the room is full.");
			
		boolean bedNumberExists = listOfBeds.stream().anyMatch((bed) -> bed.getBedNumber() == bedRequestDTO.getBedNumber());
		
		if(bedNumberExists) throw new IllegalArgumentException("Bed Number "+bedRequestDTO.getBedNumber()+" already exists in room number "+bedRequestDTO.getRoomNumber());
		
		Bed bed = BedBuilder.buildBed(bedRequestDTO, room);
		Bed addedBed = bedRepository.save(bed);
		return BedDTOBuilder.buildBedDetailsResponseDTOFromBed(addedBed);
	}

	@Override
	public BedDetailsResponseDTO updateBedInRoom(long roomNumber, long bedNumber, BedRequestDTO bedRequestDTO) {
		Room room = findRoomByRoomNumber(roomNumber);
		Bed bed = findBedByBedNumber(bedNumber, room);
		bed.setIsOccupied(!bed.getIsOccupied());
		Bed updatedBed = bedRepository.save(bed);
		return BedDTOBuilder.buildBedDetailsResponseDTOFromBed(updatedBed);
	}
	
	@Override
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
	public List<BedDetailsResponseDTO> getVacantBedsByRoomNumber(long roomNumber) {
		Room room = findRoomByRoomNumber(roomNumber);
		List<Bed> listOfBeds = room.getListOfBeds();
		List<Bed> vacantBedsList = listOfBeds
		.stream()
		.filter((bed) -> bed.getIsOccupied() != false)
		.toList();
		
		if(vacantBedsList.isEmpty()) throw new BedUnavailableException("No vacant beds available in room number "+roomNumber);
		
		return vacantBedsList
				.stream()
				.map(BedDTOBuilder::buildBedDetailsResponseDTOFromBed)
				.toList();
	}

	@Override
	public List<BedDetailsResponseDTO> getBedsByRoomId(long roomNumber) {
		findRoomByRoomNumber(roomNumber);
		List<Bed> beds = bedRepository.findByRoomRoomNumber(roomNumber);
		
		if(beds.isEmpty()) throw new BedNotFoundException("No beds found for room number: "+roomNumber);
		
		return beds.stream()
				.map(BedDTOBuilder::buildBedDetailsResponseDTOFromBed)
				.toList();
	}
	
	private Room findRoomByRoomNumber(Long roomNumber) {
		return roomRepository.findById(roomNumber).orElseThrow(() -> new RoomNotFoundException("Room Number "+roomNumber+" doesn't exist."));
	}
	
	private Bed findBedByBedNumber(long bedNumber, Room room) {
		return bedRepository.findByBedNumberAndRoom(bedNumber, room).orElseThrow(() -> new BedNotFoundException("Bed Not Found with BedNumber: "+bedNumber+" in Room Number: "+room.getRoomNumber()));
	}
}
