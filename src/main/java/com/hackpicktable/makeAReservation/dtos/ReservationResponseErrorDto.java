package com.hackpicktable.makeAReservation.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ReservationResponseErrorDto {

	@JsonProperty("error")
	private String error;

	@JsonProperty("code")
	private String code;

}
