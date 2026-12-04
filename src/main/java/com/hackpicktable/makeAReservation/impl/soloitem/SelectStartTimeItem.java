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

	public void evaluateXpathFromNameText(List<LocalTime> listStartTime) {
		String xpath = findReservationTimeLabelXPath();
		common(listStartTime, xpath);
	}

	private String findReservationTimeLabelXPath() {
		var label = page.locator("xpath=//label[contains(normalize-space(.), 'Heure de réservation')]").first();
		String xpath = (String) label.evaluate("""
				element => {
				  const parts = [];
				  for (let current = element; current && current.nodeType === Node.ELEMENT_NODE; current = current.parentElement) {
				    const siblings = current.parentElement
				      ? Array.from(current.parentElement.children).filter(sibling => sibling.tagName === current.tagName)
				      : [current];
				    const index = siblings.indexOf(current) + 1;
				    parts.unshift(current.tagName.toLowerCase() + (siblings.length > 1 ? `[${index}]` : ''));
				  }
				  return '/' + parts.join('/');
				}
				""");
		assert xpath != null;
		if (xpath.matches(".*/label(?:\\[\\d+\\])?$")) {
			xpath = xpath.substring(0, xpath.lastIndexOf('/'));
			xpath = xpath.substring(0, xpath.lastIndexOf('/'));
		}
		return "xpath=" + xpath;
	}

	public void selectStartTime1(List<LocalTime> listStartTime) {
		String xpath = "xpath=/html/body/div/div[2]/div/div[2]/form/div[4]/div[2]";
		common(listStartTime, xpath);
	}

	public void selectStartTime4(List<LocalTime> listStartTime) {
		String xpath = "xpath=/html/body/div/div[2]/div/div[2]/form/div[5]/div[2]";
		common(listStartTime, xpath);
	}

	public void selectStartTime2() {
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[2]/div[2]/div[1]")
				.click();
	}

	public void selectStartTime3() {
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[2]/div[2]/div[1]/div")
				.click();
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

}
