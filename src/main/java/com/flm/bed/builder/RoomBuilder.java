package com.flm.bed.builder;

import java.util.ArrayList;
import java.util.List;

import com.flm.bed.dto.BedRequestDTO;
import com.flm.bed.dto.RoomRequestDTO;
import com.flm.bed.model.Bed;
import com.flm.bed.model.Room;

public class RoomBuilder {

	public static Room buildRoomFromRoomDto(RoomRequestDTO roomRequestDTO) {
		return Room.builder()
				.roomNumber(roomRequestDTO.getRoomNumber())
				.roomCapacity(roomRequestDTO.getRoomCapacity())
				.roomType(roomRequestDTO.getRoomType())
				.listOfBeds(buildBedFromBedRequestDto(roomRequestDTO.getBeds()))
				.build();
	}
	
	private static List<Bed> buildBedFromBedRequestDto(List<BedRequestDTO> bedRequestDTOs) {
		List<Bed> bedsList = new ArrayList<>();
		if(bedRequestDTOs != null) {
			for(BedRequestDTO dto: bedRequestDTOs) {
				Bed bed = new Bed();
				bed.setBedNumber(dto.getBedNumber());
				bed.setIsOccupied(dto.isOccupied());
				bed.setPatientId(0L);
				bedsList.add(bed);
			}
		}
		
		return bedsList;
	}
	
}
