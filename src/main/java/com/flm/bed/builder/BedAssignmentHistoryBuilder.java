package com.flm.bed.builder;

import java.util.List;

import com.flm.bed.dto.BedAssignmentHistoryDto;
import com.flm.bed.model.BedAssignmentHistory;

public class BedAssignmentHistoryBuilder {

	public static List<BedAssignmentHistoryDto> buildBedAssignmentHistoryDTOFromBedHistory(List<BedAssignmentHistory> bedHistory) {
		return bedHistory.stream().map(history -> BedAssignmentHistoryDto.builder()
						.bedAssignmentHistoryId(history.getId())
						.bedNumber(history.getBed().getBedNumber())
						.assignedAt(history.getAssignedAt())
						.vacatedAt(history.getVacatedAt())
						.patientId(history.getPatientId()).build()).toList();
	}
}
