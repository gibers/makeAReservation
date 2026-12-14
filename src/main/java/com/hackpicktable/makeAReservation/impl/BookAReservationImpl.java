package com.hackpicktable.makeAReservation.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.hackpicktable.makeAReservation.dtos.LastUsedFirstAndLastNameDto;
import com.hackpicktable.makeAReservation.dtos.PreviousReservationDto;
import com.hackpicktable.makeAReservation.dtos.ReservationRequestDto;
import com.hackpicktable.makeAReservation.dtos.ReservationResponseDto;
import com.hackpicktable.makeAReservation.dtos.ReservationResponseErrorDto;
import com.hackpicktable.makeAReservation.dtos.ReservationToSaveDto;
import com.hackpicktable.makeAReservation.impl.soloitem.NumberOfPeopleItem;
import com.hackpicktable.makeAReservation.impl.soloitem.SelectDateInCalendarItem;
import com.hackpicktable.makeAReservation.impl.soloitem.SelectPreferencePlacementItem;
import com.hackpicktable.makeAReservation.impl.soloitem.SelectStartTimeItem;
import com.hackpicktable.makeAReservation.impl.soloitem.SelectZoneSouhaiteItem;
import com.hackpicktable.makeAReservation.restclient.ClientPicktable;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.WaitForSelectorState;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class BookAReservationImpl {

	private final Page page;
	private final RestClient restClient;
	private final ClientPicktable clientPicktable;
	private final ObjectMapper objectMapper;
	private final NumberOfPeopleItem numberOfPeopleItem;
	private final SelectStartTimeItem selectStartTimeItem;
	private final SelectPreferencePlacementItem selectPreferencePlacementItem;
	private final SelectZoneSouhaiteItem selectZoneSouhaiteItem;
	private final ObjectProvider<SelectDateInCalendarItem> selectDateInCalendarItemProvider;

	private static final ScopedValue<ReservationDetails> ESTABLISHMENT_SLUG = ScopedValue.newInstance();

	public void execute() {
		PreviousReservationDto previousReservationDto = clientPicktable.getNextEstablishment();
		log.debug("next establishment from the app clientpicktable, to book on: {}", previousReservationDto.slug());
		page.navigate("https://piktable.ch/" + previousReservationDto.slug());

		LastUsedFirstAndLastNameDto prenomNom = this.clientPicktable.getLastUsedFirstLastName();
		var reservationDetails = ReservationDetails.builder()
				.slug(previousReservationDto.slug())
				.firstName(prenomNom.firstName())
				.lastName(prenomNom.lastName())
				.email(prenomNom.email())
				.publicIP(getPublicIpInScopedValue())
				.listStartTime(previousReservationDto.listStartTime())
				.build();
		ScopedValue.where(ESTABLISHMENT_SLUG, reservationDetails).run(this::fillFormAndSaveResult);
	}

	private void fillFormAndSaveResult() {
		try {
			Thread.sleep(2000);
		}
		catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form")
				.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(1000));
		try {
			if (List.of("citios", "chez-seb", "le-self", "vally", "vignier", "le-comptoir-de-valerie")
					.contains(ESTABLISHMENT_SLUG.get().getSlug())) {
				fillTheForm1();
			} else if (List.of("dalpazzo", "poste-ropraz", "zao-cafe", "le-pont-de-brent").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
				fillTheForm2();
			} else if (List.of("hotel-cailler", "restoswiss").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
				fillTheForm3();
			} else if (List.of("leterminus").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
				fillTheForm4();
			} else if (List.of("the-barista-lab", "la-tour-lutry").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
				fillTheForm5();
			} else {
				fillTheForm1();
			}
		}
		catch (JsonProcessingException e) {
			throw new RuntimeException(e);
		}
		this.sendToClientPicktable();
	}

	private void fillTheForm1() throws JsonProcessingException {
		selectDateInCalendarHat();
		clickButtonEnInterieur();
		selectNumberOfPeopleHat();
		selectStartTimeHat();
		fillCustomerData();
		waitForManualHumanVerification();
		clickConfirmReservation();
	}

	private void fillTheForm2() throws JsonProcessingException {
		selectNumberOfPeopleHat();
		selectDateInCalendarHat();
		selectLuCetteNoteEtAccepte();
		selectStartTimeHat();
		fillCustomerData();
		selectQuelMenuVoulezVous();
		waitForManualHumanVerification();
		clickConfirmReservation();
	}

	private void fillTheForm3() throws JsonProcessingException {
		selectZonesHat();
		selectNumberOfPeopleHat();
		selectDateInCalendarHat();
		selectStartTimeHat();
		fillCustomerData();
		waitForManualHumanVerification();
		clickConfirmReservation();
	}

	private void fillTheForm4() throws JsonProcessingException {
		selectPreferencePlacementHat();
		selectZonesHat();
		selectNumberOfPeopleHat();
		selectDateInCalendarHat();
		selectStartTimeHat();
		fillCustomerData();
		waitForManualHumanVerification();
		clickConfirmReservation();
	}

	private void fillTheForm5() throws JsonProcessingException {
		selectPreferencePlacementHat();
		selectNumberOfPeopleHat();
		selectDateInCalendarHat();
		selectStartTimeHat();
		fillCustomerData();
		waitForManualHumanVerification();
		clickConfirmReservation();
	}

	private void selectLuCetteNoteEtAccepte() {
		if (List.of("le-pont-de-brent").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			page.locator("xpath=//*[@id='book-ack-843bd5ca-faab-47c6-8f0a-57a049d87da5']").click();
		}
	}

	private void selectQuelMenuVoulezVous() {
		if (List.of("le-pont-de-brent").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			page.locator("xpath=//*[@id='book-27f374c9-61ee-41d6-a0cc-0ab4378583da-0']").click();
		}
	}

	private void selectPreferencePlacementHat() {
		if (List.of("leterminus").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			selectPreferencePlacementItem.selectPreferencePlacement();
		} else {
			page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[2]/div[1]/div/div[2]/label[1]")
					.click();
		}
	}

	private void selectZonesHat() {
		if (List.of("leterminus").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			selectZoneSouhaiteItem.selectZoneSouhaite();
		} else {
			page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[2]/div[1]/div/div[2]/button[1]")
					.click();
		}
	}

	private void sendToClientPicktable() {
		ReservationDetails reservationDetails = ESTABLISHMENT_SLUG.get();
		ReservationToSaveDto.ReservationToSaveDtoBuilder reservationToSaveDtoBuilder = ReservationToSaveDto.builder()
				.firstName(reservationDetails.getReservationRequestDto().getCustomer().getFirstName())
				.lastName(reservationDetails.getReservationRequestDto().getCustomer().getLastName())
				.email(reservationDetails.getReservationRequestDto().getCustomer().getEmail())
				.publicIP(reservationDetails.getPublicIP())
				.httpStatus(reservationDetails.getReservationResponseDto().getHttpStatus())
				.success(reservationDetails.getReservationResponseDto().getSuccess())
				.establishmentId(reservationDetails.getReservationRequestDto().getEstablishmentId())
				.dateReservation(reservationDetails.getReservationRequestDto().getReservation().getDate())
				.startTime(reservationDetails.getReservationRequestDto().getReservation().getStartTime())
				.numberOfGuests(reservationDetails.getReservationRequestDto().getReservation().getNumberOfPeople())
				.errorMessage(reservationDetails.getReservationResponseDto().getErrorMessage())
				;

		if (reservationDetails.getReservationResponseDto().getReservation() != null) {
			reservationToSaveDtoBuilder
					.reservationId(reservationDetails.getReservationResponseDto().getReservation().getIdReservation());
		}
		if (reservationDetails.getReservationRequestDto().getReservation().getTableId() != null) {
			reservationToSaveDtoBuilder.tischId(reservationDetails.getReservationRequestDto().getReservation().getTableId());
		} else if (reservationDetails.getReservationRequestDto().getReservation().getCombinedTableId() != null) {
			reservationToSaveDtoBuilder.tischId(reservationDetails.getReservationRequestDto().getReservation().getCombinedTableId());
		}

		this.clientPicktable.sendReservationToClientpicktable(reservationToSaveDtoBuilder.build());
	}

	private void selectDateInCalendarHat() {
		SelectDateInCalendarItem selectDateInCalendarItem = this.selectDateInCalendarItemProvider.getObject();
		if (List.of("citios", "chez-seb", "le-self", "ponte-vecchio", "vally", "vignier", "le-comptoir-de-valerie")
				.contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			selectDateInCalendarItem.selectDateInCalendar1();
		} else if (List.of("dalpazzo", "hotel-cailler", "poste-ropraz", "restoswiss", "the-barista-lab", "zao-cafe", "la-tour"
						+ "-lutry", "le-pont-de-brent")
				.contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			selectDateInCalendarItem.selectDateInCalendar2();
		} else if (List.of("leterminus").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			selectDateInCalendarItem.selectDateInCalendar3();
		}
		checkAvailableTableForThatDate();
		modifyListStartTimeInScopedValue(selectDateInCalendarItem.getDateReservation());
	}

	private void checkAvailableTableForThatDate() {
		var availabilityMessage = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[1]/div/div");
		var noAvailabilityMessage = availabilityMessage.count() > 0
				&& availabilityMessage.innerText().contains("Désolé, aucune table n'est disponible pour cette date");
		if (noAvailabilityMessage) {
			throw new RuntimeException("No available table for that date");
		}
	}

	private void modifyListStartTimeInScopedValue(LocalDate dateReservation) {
		assert dateReservation != null;
		List<LocalTime> listStartTime = this.clientPicktable.getListStartTime(ESTABLISHMENT_SLUG.get().getSlug(), dateReservation);
		ESTABLISHMENT_SLUG.get().setListStartTime(listStartTime);
	}

	private void clickButtonEnInterieur() {
		var indoorOption = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div/div[2]/label[1]");
		if (indoorOption.count() > 0 && indoorOption.isVisible() && indoorOption.isEnabled()) {
			indoorOption.click();
		}
	}

	private void selectNumberOfPeopleHat() {
		if (List.of("citios", "le-self").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.numberOfPeopleItem.selectNumberOfPeople2();
		} else if (List.of("dalpazzo", "poste-ropraz", "zao-cafe", "le-pont-de-brent").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.numberOfPeopleItem.selectNumberOfPeople3();
		} else if (List.of("hotel-cailler", "restoswiss", "the-barista-lab", "la-tour-lutry").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.numberOfPeopleItem.selectNumberOfPeople4();
		} else if (List.of("leterminus").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.numberOfPeopleItem.selectNumberOfPeople5();
		} else if (List.of("ponte-vecchio", "vally").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.numberOfPeopleItem.selectNumberOfPeople6();
		} else if (List.of("le-comptoir-de-valerie").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.numberOfPeopleItem.selectNumberOfPeople7();
		} else {
			this.numberOfPeopleItem.selectNumberOfPeople1();
		}
	}

	private void selectStartTimeHat() {
		if (List.of("citios").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.selectStartTimeItem.selectStartTime2();
		} else if (List.of("le-self").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.selectStartTimeItem.selectStartTime3();
		} else if (List.of("le-comptoir-de-valerie", "le-pont-de-brent").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			this.selectStartTimeItem.selectStartTime4(ESTABLISHMENT_SLUG.get().getListStartTime());
		} else {
			this.selectStartTimeItem.evaluateXpathFromNameText(ESTABLISHMENT_SLUG.get().getListStartTime());
		}
	}

	private void fillCustomerData() {
		fillFirstName();
		fillLastName();
		fillEmail();
		fillPhoneNumber();
		if (List.of("chez-seb").contains(ESTABLISHMENT_SLUG.get().getSlug())) {
			ensureBookingOptionChecked();
		}
	}

	private void fillFirstName() {
		page.locator("xpath=//*[@id='firstName']").fill(ESTABLISHMENT_SLUG.get().getFirstName());
	}

	private void fillLastName() {
		page.locator("xpath=//*[@id='lastName']").fill(ESTABLISHMENT_SLUG.get().getLastName());
	}

	private void fillEmail() {
		page.locator("xpath=//*[@id='email']").fill(ESTABLISHMENT_SLUG.get().getEmail());
	}

	private void fillPhoneNumber() {
		page.locator("xpath=//*[@id='phone']").fill(generateRandomPhoneNumber());
	}

	private String generateRandomPhoneNumber() {
		ThreadLocalRandom random = ThreadLocalRandom.current();
		return String.format(Locale.ROOT, "+41 76 %03d %02d %02d",
				random.nextInt(1000), random.nextInt(100), random.nextInt(100));
	}

	private void ensureBookingOptionChecked() {
		var bookingOption = page.locator("xpath=//*[@id='book-8abc6d28-c42f-493c-9649-608e2ddaa495-1']");
		if (!"true".equals(bookingOption.getAttribute("aria-checked"))) {
			bookingOption.click();
		}
	}

	private void waitForManualHumanVerification() {
//		try {
//			Thread.sleep(3000);
//		}
//		catch (InterruptedException e) {
//			throw new RuntimeException(e);
//		}
		page.pause();
	}

	private void clickConfirmReservation() throws JsonProcessingException {
		Response response = page.waitForResponse(
				candidate -> "https://jncefchkxwzhcyqqqatt.supabase.co/functions/v1/create-reservation"
						.equals(candidate.url())
						&& "POST".equals(candidate.request().method()),
				() -> page.locator("xpath=//button[normalize-space(.)='Confirmer la réservation']").click());

		Request request = response.request();
		ReservationRequestDto reservationRequestDto = objectMapper.readValue(request.postData(), ReservationRequestDto.class);

		log.debug("POST request JSON: {}", reservationRequestDto);
		log.debug("POST response status: {}", response.status());
		log.debug("POST response body: {}", response.text());
		try {
			setReservationResponseInScopedValue(response);
			ESTABLISHMENT_SLUG.get().setReservationRequestDto(reservationRequestDto);
		} catch (JsonProcessingException exception) {
			throw new IllegalStateException("Could not deserialize reservation response JSON", exception);
		}
	}

	private void setReservationResponseInScopedValue(Response response) throws JsonProcessingException {
		ReservationResponseDto reservationResponseDto = null;
		ReservationResponseErrorDto reservationResponseErrorDto = null;
		try {
			reservationResponseDto = objectMapper.readValue(response.text(), ReservationResponseDto.class);
		} catch (UnrecognizedPropertyException exception) {
			reservationResponseErrorDto = objectMapper.readValue(response.text(), ReservationResponseErrorDto.class);
		}
		reservationResponseDto = buildReservationResponseDto(reservationResponseDto, reservationResponseErrorDto, response.status());
		log.debug("POST response body after transformation: {} {}", reservationResponseDto, reservationResponseErrorDto);

		ESTABLISHMENT_SLUG.get().setReservationResponseDto(reservationResponseDto);
	}

	private ReservationResponseDto buildReservationResponseDto(ReservationResponseDto reservationResponseDto,
			ReservationResponseErrorDto reservationResponseErrorDto, int responseStatus) {
		if (reservationResponseDto != null) {
			if (reservationResponseDto.getReservation() == null) {
				reservationResponseDto.setHttpStatus(400);
				reservationResponseDto.setSuccess(false);
			} else {
				reservationResponseDto.setHttpStatus(responseStatus);
			}
			return reservationResponseDto;
		}
		return ReservationResponseDto.builder()
				.httpStatus(responseStatus)
				.success(false)
				.errorMessage(reservationResponseErrorDto.getError())
				.build();
	}

	private String getPublicIpInScopedValue() {
		try {
			String publicIp = restClient.get()
					.uri("https://api.ipify.org")
					.retrieve()
					.body(String.class);
			String publicIP = publicIp == null ? "indisponible" : publicIp.trim();
			log.debug("Adresse IP publique de l'hôte Spring Boot: {}", publicIP);
			return publicIP;
		} catch (RestClientException exception) {
			log.debug("Impossible de récupérer l'adresse IP publique de l'hôte Spring Boot", exception);
		}
		return "indisponible";
	}

}
