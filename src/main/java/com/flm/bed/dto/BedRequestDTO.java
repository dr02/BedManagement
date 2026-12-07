package com.flm.bed.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BedRequestDTO {
	@Positive private long bedNumber;
	@Positive private long roomNumber;
	@NotNull private boolean isOccupied;
}
