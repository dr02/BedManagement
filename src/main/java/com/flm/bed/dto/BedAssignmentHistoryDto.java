package com.flm.bed.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BedAssignmentHistoryDto {
	private long bedAssignmentHistoryId;
	private long bedNumber;
	private long patientId;
	private LocalDateTime assignedAt;
	private LocalDateTime vacatedAt;
	public BedAssignmentHistoryDto(LocalDateTime vacatedAt, int bedNumber, long patientId) {
		super();
		this.bedNumber = bedNumber;
		this.patientId = patientId;
		this.vacatedAt = vacatedAt;
	}
	public BedAssignmentHistoryDto(int bedNumber, long patientId, LocalDateTime assignedAt) {
		super();
		this.bedNumber = bedNumber;
		this.patientId = patientId;
		this.assignedAt = assignedAt;
	}
}
