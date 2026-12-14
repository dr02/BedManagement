package com.flm.bed.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flm.bed.builder.BedAssignmentHistoryBuilder;
import com.flm.bed.builder.BedDTOBuilder;
import com.flm.bed.dao.BedAssignmentHistoryRepository;
import com.flm.bed.dao.BedRepository;
import com.flm.bed.dto.BedAssignmentHistoryDto;
import com.flm.bed.dto.BedDetailsResponseDTO;
import com.flm.bed.exception.BedNotFoundException;
import com.flm.bed.exception.BedUnavailableException;
import com.flm.bed.model.Bed;
import com.flm.bed.model.BedAssignmentHistory;
import com.flm.bed.service.BedAssignmentHistoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BedAssignmentHistoryServiceImpl implements BedAssignmentHistoryService {
	
	private final BedAssignmentHistoryRepository bedAssignmentHistoryRepository;
	private final BedRepository bedRepository;
	
	@Override
	@Transactional
	public BedDetailsResponseDTO assignBed(long bedNumber, String patientId) {
		Bed bed = findBedByBedNumber(bedNumber);
		if(bed.getIsOccupied()) throw new BedUnavailableException("Bed "+bedNumber+" is already occupied.");
		
		long patientIdLong = Long.parseLong(patientId);
		
		bed.setIsOccupied(true);
		bed.setPatientId(patientIdLong);
		
		BedAssignmentHistory bedAssignmentHistory = new BedAssignmentHistory(bed, patientIdLong, LocalDateTime.now());
		Bed savedBed = bedRepository.save(bed);
		bedAssignmentHistoryRepository.saveAndFlush(bedAssignmentHistory);
		
		return BedDTOBuilder.buildBedDetailsResponseDTOFromBed(savedBed);
	}

	@Override
	@Transactional
	public BedDetailsResponseDTO vacateBed(long roomNumber, long bedNumber) {
		Bed bed = findBedByBedNumber(bedNumber);
		
		BedAssignmentHistory bedAssignmentHistory = bedAssignmentHistoryRepository.findTopByBed_BedNumberAndVacatedAtIsNullOrderByAssignedAtDesc(bed.getBedNumber());
		
		if (bedAssignmentHistory == null) {
			throw new IllegalArgumentException("No active bed assignment found for bed "+bedNumber);
		}
		
		bed.setIsOccupied(false);
		bed.setPatientId(0L);
		Bed updatedBed = bedRepository.save(bed);
		
		bedAssignmentHistory.setVacatedAt(LocalDateTime.now());
		bedAssignmentHistoryRepository.save(bedAssignmentHistory);
		return BedDTOBuilder.buildBedDetailsResponseDTOFromBed(updatedBed);
	}

	@Override
	public List<BedAssignmentHistoryDto> getHistoryByBedNumber(Long bedNumber) {
		Bed bed = findBedByBedNumber(bedNumber);
		List<BedAssignmentHistory> bedHistory = bedAssignmentHistoryRepository.findByBed(bed).orElseGet(() -> new ArrayList<>());
		if(bedHistory.isEmpty()) return List.of();
		List<BedAssignmentHistoryDto> bedHistoryDTO = BedAssignmentHistoryBuilder.buildBedAssignmentHistoryDTOFromBedHistory(bedHistory);
		return bedHistoryDTO;
	}
	
	private Bed findBedByBedNumber(long bedNumber) {
		return bedRepository.findByBedNumber(bedNumber).orElseThrow(() -> new BedNotFoundException("Bed Not Found with BedNumber: "+bedNumber));
	}
}
