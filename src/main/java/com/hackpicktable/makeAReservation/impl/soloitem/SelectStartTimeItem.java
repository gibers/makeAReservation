package com.hackpicktable.makeAReservation.impl.soloitem;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Component;

import com.microsoft.playwright.Page;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class SelectStartTimeItem {

	private final Page page;

	public void selectStartTime1(List<LocalTime> listStartTime) {
		String xpath = "xpath=/html/body/div/div[2]/div/div[2]/form/div[4]/div[2]";
		common(listStartTime, xpath);
	}

	public void selectStartTime4(List<LocalTime> listStartTime) {
		String xpath = "xpath=/html/body/div/div[2]/div/div[2]/form/div[5]/div[2]";
		common(listStartTime, xpath);
	}

	private void common(List<LocalTime> listStartTime, String xpath) {
		if (listStartTime == null || listStartTime.isEmpty()) {
			throw new IllegalStateException("No preferred reservation times were provided.");
		}

		boolean timeSelected = false;
		for (LocalTime startTime : listStartTime) {
			String formattedTime = startTime.format(DateTimeFormatter.ofPattern("HH:mm"));
			var timeButtons = page.locator(xpath + "//button[.//span[normalize-space(.)='" + formattedTime + "'] and not(@disabled)]");
			if (timeButtons.count() > 0) {
				timeButtons.first().click();
				timeSelected = true;
				break;
			}
		}
		if (!timeSelected) {
			throw new IllegalStateException("No preferred reservation time is available in the DOM.");
		}
	}

	public void selectStartTime2() {
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[2]/div[2]/div[1]")
				.click();
	}

	public void selectStartTime3() {
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[2]/div[2]/div[1]/div")
				.click();
	}

}
