package com.flm.bed.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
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
public class RoomRequestDTO {
	@NotNull @Positive private Long roomNumber;
	@NotBlank(message = "Room type must present") private String roomType;
	@Positive private Long roomCapacity;
	private List<BedRequestDTO> beds;
}
