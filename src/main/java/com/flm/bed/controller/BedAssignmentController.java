package com.flm.bed.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.flm.bed.dto.BedAssignmentHistoryDto;
import com.flm.bed.dto.BedDetailsResponseDTO;
import com.flm.bed.service.BedAssignmentHistoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bed")
@RequiredArgsConstructor
@Tag(name = "Bed Assignment Management", description = "APIs to assign, vacate beds and get bed history.")
public class BedAssignmentController {

	private final BedAssignmentHistoryService bedAssignmentHistoryService;
	
	@PostMapping("/assign-bed/{bedNumber}/{patientId}")
	@Operation(summary = "Assigns bed to requested patient")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Successfully assigns bed to requested patient"),
		@ApiResponse(responseCode = "404", description = "Requested bed not found")
	})
	public ResponseEntity<BedDetailsResponseDTO> assignBed(@PathVariable long bedNumber, @PathVariable String patientId) {
		BedDetailsResponseDTO bedDetailsResponseDTO = bedAssignmentHistoryService.assignBed(bedNumber, patientId);
		return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(bedDetailsResponseDTO);
	}
	
	@PutMapping("/vacate-bed/{roomNumber}/{bedNumber}")
	@Operation(summary = "Vacates assigned bed in the given room number")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Successfully vacates assigned bed from the given room number."),
		@ApiResponse(responseCode = "409", description = "No active bed found")
	})
	public ResponseEntity<BedDetailsResponseDTO> vacateBed(@PathVariable long roomNumber, @PathVariable long bedNumber) {
		BedDetailsResponseDTO bedDetailsResponseDTO = bedAssignmentHistoryService.vacateBed(roomNumber, bedNumber);
		return ResponseEntity.status(HttpStatusCode.valueOf(201)).body(bedDetailsResponseDTO);
	}
	
	@GetMapping("/bed-history/{bedNumber}")
	@Operation(summary = "Get history of a bed", description = "Details like when given bed number was assigned to patients and when it was vacated")
	@ApiResponse(responseCode = "200", description = "Returns history of requested bed")
	public ResponseEntity<List<BedAssignmentHistoryDto>> getHistoryByBed(@PathVariable long bedNumber) {
		List<BedAssignmentHistoryDto> historyByBedNumber = bedAssignmentHistoryService.getHistoryByBedNumber(bedNumber);
		return ResponseEntity.status(HttpStatus.OK).body(historyByBedNumber);
	}
}
