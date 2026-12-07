package com.flm.bed.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flm.bed.model.Bed;
import com.flm.bed.model.BedAssignmentHistory;

public interface BedAssignmentHistoryRepository extends JpaRepository<BedAssignmentHistory, Long>{
	
	Optional<List<BedAssignmentHistory>> findByBed(Bed bed);
	BedAssignmentHistory findTopByBed_BedNumberAndVacatedAtIsNullOrderByAssignedAtDesc(long bedNumber);
}
