package com.hackpicktable.makeAReservation.restclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.hackpicktable.makeAReservation.dtos.PreviousReservationDto;
import com.hackpicktable.makeAReservation.dtos.ReservationToSaveDto;

@Component
public class ClientPicktable {
	private final RestClient restClient;
	private final String nextEstablishmentUrl;
	private final String saveReservationUrl;

	public ClientPicktable(RestClient.Builder restClientBuilder,
			@Value("${clientpicktable.next-establishment-url}") String nextEstablishmentUrl,
			@Value("${clientpicktable.save-reservation-url}") String saveReservationUrl) {
		this.restClient = restClientBuilder.build();
		this.nextEstablishmentUrl = nextEstablishmentUrl;
		this.saveReservationUrl = saveReservationUrl;
	}

	public PreviousReservationDto getNextEstablishment() {
		return restClient.get()
				.uri(nextEstablishmentUrl)
				.retrieve()
				.body(PreviousReservationDto.class);
	}

	public void sendReservationToClientpicktable(ReservationToSaveDto request) {
		restClient.post()
				.uri(saveReservationUrl)
				.body(request)
				.retrieve()
				.toBodilessEntity();
	}

}
