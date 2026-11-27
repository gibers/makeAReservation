package com.hackpicktable.makeAReservation.dtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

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
public class ReservationToSaveDto {

	private String firstName;
	private String lastName;
	private String email;
	private String publicIP;

	private String errorMessage;
	private UUID reservationId;
	private Integer httpStatus;
	private Boolean success;
	private UUID establishmentId;
	private LocalDate dateReservation;
	private LocalTime startTime;
	private UUID tischId;
	private int numberOfGuests;

}
