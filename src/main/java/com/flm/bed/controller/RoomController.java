package com.flm.bed.controller;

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

import com.flm.bed.dto.RoomRequestDTO;
import com.flm.bed.dto.RoomResponseDTO;
import com.flm.bed.service.RoomService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rooms")
@Tag(name = "Room Management", description = "APIs to get, add, update, delete rooms")
public class RoomController {
	
	private final RoomService roomService;
	
	@PostMapping("/add-room")
	@Operation(summary = "Adds new room")
	public ResponseEntity<RoomResponseDTO> addRoom(@RequestBody @Valid RoomRequestDTO roomRequestDTO) {
		RoomResponseDTO roomResponseDTO = roomService.addRoom(roomRequestDTO);
		return new ResponseEntity<RoomResponseDTO>(roomResponseDTO, HttpStatus.CREATED);
	}
	
	@PutMapping("/update-rooms/{roomNumber}")
	@Operation(summary = "Updates existing room")
	public ResponseEntity<RoomResponseDTO> updateRoom(@PathVariable long roomNumber, @RequestBody @Valid RoomRequestDTO roomRequestDTO) {
		RoomResponseDTO roomResponseDTO = roomService.updateRoom(roomNumber, roomRequestDTO);
		return ResponseEntity.ok(roomResponseDTO);
	}
	
	@DeleteMapping("/delete-rooms/{roomNumber}")
	@Operation(summary = "Removes existing room")
	public ResponseEntity<Boolean> removeRoom(@PathVariable long roomNumber) {
		Boolean isRoomRemoved = roomService.removeRoom(roomNumber);
		return ResponseEntity.ok(isRoomRemoved);
	}
	
	@GetMapping("/get-all-rooms")
	@Operation(summary = "Gets all room details. Default size is 10. Empty data is returned if given room number do not exist")
	public ResponseEntity<Page<RoomResponseDTO>> getAllRooms(@PageableDefault(size = 10, sort = "roomNumber")Pageable pageable) {
		Page<RoomResponseDTO> allRooms = roomService.getAllRooms(pageable);
		return ResponseEntity.ok(allRooms);
	}
	
	
}
