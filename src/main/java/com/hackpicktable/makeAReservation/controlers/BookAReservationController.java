package com.hackpicktable.makeAReservation.controlers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hackpicktable.makeAReservation.dtos.PreviousReservationDto;
import com.hackpicktable.makeAReservation.impl.BookAReservationImpl;
import com.hackpicktable.makeAReservation.restclient.ClientPicktable;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@RequestMapping("/browser")
@Slf4j
public class BookAReservationController {

	private final BookAReservationImpl bookAReservationImpl;
	private final ClientPicktable clientPicktable;

	@GetMapping("/book")
	public void bookAReservation() throws InterruptedException {
		PreviousReservationDto previousReservationDto;
		int gardeFou = 0;
		do {
			bookAReservationImpl.execute();
			previousReservationDto = clientPicktable.getLastReservation();
			Thread.sleep(3000);
		} while (previousReservationDto.previousHttpStatus() == 200 && gardeFou++ < 10);

	}

}
