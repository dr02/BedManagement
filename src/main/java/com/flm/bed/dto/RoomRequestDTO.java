package com.flm.bed.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
	@Positive private long roomNumber;
	@NotBlank(message = "Room type must present") private String roomType;
	@Positive private long roomCapacity;
	@NotEmpty private List<BedRequestDTO> beds;
}
