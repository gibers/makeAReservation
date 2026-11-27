package com.hackpicktable.makeAReservation.controlers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hackpicktable.makeAReservation.impl.BookAReservationImpl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@AllArgsConstructor
@RequestMapping("/browser")
@Slf4j
public class BookAReservationController {

	private final BookAReservationImpl bookAReservationImpl;

	@GetMapping("/book")
	public void bookAReservation() {
		bookAReservationImpl.execute();
	}

}
