package com.flm.bed.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.flm.bed.dto.BedDetailsResponseDTO;
import com.flm.bed.dto.BedRequestDTO;
import com.flm.bed.service.BedService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bed")
@RequiredArgsConstructor
@Tag(name = "Bed Management", description = "APIs to add new, update, delete, and vacate bed in a room")
public class BedController {
	
	private final BedService bedService;
	
	@PostMapping("/add-bed")
	@Operation(summary = "Adds a new bed to a room")
	public ResponseEntity<String> addBedInRoom(@RequestBody @Valid BedRequestDTO bedRequestDTO) {
		BedDetailsResponseDTO bedDetailsResponseDTO = bedService.addBedInRoom(bedRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body("Successfully added Bed Number "+bedDetailsResponseDTO.getBedNumber()+" into Room Number "+bedDetailsResponseDTO.getRoomNumber());
	}
	
	@PutMapping("/update-bed/{roomNumber}/{bedNumber}")
	@Operation(summary = "Update existing bed in given room")
	public ResponseEntity<BedDetailsResponseDTO> updateBedInRoom(@PathVariable long roomNumber, @PathVariable long bedNumber, @RequestBody @Valid BedRequestDTO bedRequestDTO) {
		BedDetailsResponseDTO bedDetailsResponseDto = bedService.updateBedInRoom(roomNumber, bedNumber, bedRequestDTO);
		return ResponseEntity.ok(bedDetailsResponseDto);
	}
	
	@DeleteMapping("/delete-bed/{roomNumber}/{bedNumber}")
	@Operation(summary = "Removes bed from given room")
	public ResponseEntity<String> removeBed(@PathVariable long roomNumber, @PathVariable long bedNumber) {
		String successMessage = bedService.removeBed(roomNumber, bedNumber);
		return ResponseEntity.ok(successMessage);
	}
	
	@GetMapping("/get-all-beds")
	@Operation(summary = "Returns all beds from given room. Default page is 0 and size is 20. Sorted using room number")
	public ResponseEntity<Page<BedDetailsResponseDTO>> getAllBeds(@PageableDefault(size = 20, sort = "room.roomNumber") Pageable pageable) {
		Page<BedDetailsResponseDTO> allBeds = bedService.getAllBeds(pageable);
		return ResponseEntity.ok(allBeds);
	}
	
	@GetMapping("/vacant/room/{roomNumber}")
	@Operation(summary = "Updates assigned bed as vacated")
	public ResponseEntity<Page<BedDetailsResponseDTO>> getVacantBedsByRoomNumber(@PathVariable long roomNumber, @PageableDefault(size=20, sort="room.roomNumber") Pageable pageable) {
		Page<BedDetailsResponseDTO> vacantBedsByRoomNumber = bedService.getVacantBedsByRoomNumber(roomNumber, pageable);
		return ResponseEntity.ok(vacantBedsByRoomNumber);
	}
	
	@GetMapping("/room/{roomNumber}")
	@Operation(summary = "Returns all beds from a given room number")
    public ResponseEntity<Page<BedDetailsResponseDTO>> getAllBedsInRoom(@PathVariable long roomNumber, @PageableDefault(size = 20, sort = "room.roomNumber") Pageable pageable) {
		return ResponseEntity.ok(bedService.getBedsByRoomId(roomNumber, pageable));
	}
}
