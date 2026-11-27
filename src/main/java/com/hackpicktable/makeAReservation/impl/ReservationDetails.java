package com.hackpicktable.makeAReservation.impl;

import java.time.LocalTime;
import java.util.List;

import com.hackpicktable.makeAReservation.dtos.ReservationRequestDto;
import com.hackpicktable.makeAReservation.dtos.ReservationResponseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@AllArgsConstructor
@Builder
@ToString
@Data
public class ReservationDetails {
	private String slug;
	private String firstName;
	private String lastName;
	private String email;
	private ReservationResponseDto reservationResponseDto;
	private String publicIP;
	private List<LocalTime> listStartTime;
	private ReservationRequestDto reservationRequestDto;

}
