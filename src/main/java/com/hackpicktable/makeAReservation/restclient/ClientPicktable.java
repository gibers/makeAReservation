package com.hackpicktable.makeAReservation.restclient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.hackpicktable.makeAReservation.dtos.LastUsedFirstAndLastNameDto;
import com.hackpicktable.makeAReservation.dtos.PreviousReservationDto;
import com.hackpicktable.makeAReservation.dtos.ReservationToSaveDto;

@Component
public class ClientPicktable {
	private final RestClient restClient;
	private final String nextEstablishmentUrl;
	private final String saveReservationUrl;
	private final String listStartTimeUrl;
	private final String lastUsedFirstLastNameUrl;

	public ClientPicktable(RestClient.Builder restClientBuilder,
			@Value("${clientpicktable.next-establishment-url}") String nextEstablishmentUrl,
			@Value("${clientpicktable.save-reservation-url}") String saveReservationUrl,
			@Value("${clientpicktable.list-start-time-url}") String listStartTimeUrl,
			@Value("${clientpicktable.last-used-first-last-name-url}") String lastUsedFirstLastNameUrl) {
		this.restClient = restClientBuilder.build();
		this.nextEstablishmentUrl = nextEstablishmentUrl;
		this.saveReservationUrl = saveReservationUrl;
		this.listStartTimeUrl = listStartTimeUrl;
		this.lastUsedFirstLastNameUrl = lastUsedFirstLastNameUrl;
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

	public List<LocalTime> getListStartTime(String establishmentName, LocalDate date) {
		return restClient.get()
				.uri(listStartTimeUrl, establishmentName, date)
				.retrieve()
				.body(new ParameterizedTypeReference<>() {});
	}

	public @Nullable LastUsedFirstAndLastNameDto getLastUsedFirstLastName() {
		return restClient.get()
				.uri(lastUsedFirstLastNameUrl)
				.retrieve()
				.body(LastUsedFirstAndLastNameDto.class);
	}

}
