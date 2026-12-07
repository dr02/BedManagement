package com.flm.bed.service;

import java.util.List;

import com.flm.bed.dto.BedAssignmentHistoryDto;
import com.flm.bed.dto.BedDetailsResponseDTO;

public interface BedAssignmentHistoryService {
	BedDetailsResponseDTO assignBed(long bedNumber, String patientId);
	BedDetailsResponseDTO vacateBed(long roomNumber, long bedNumber);
	List<BedAssignmentHistoryDto> getHistoryByBedNumber(Long bedNumber);
}
