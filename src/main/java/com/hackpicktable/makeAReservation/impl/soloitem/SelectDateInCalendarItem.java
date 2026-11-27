package com.hackpicktable.makeAReservation.impl.soloitem;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.microsoft.playwright.Page;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class SelectDateInCalendarItem {

	private final Page page;

	public void selectDateInCalendar1() {
		int dayOfMonth = LocalDate.now().plusDays(1).getDayOfMonth();
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[2]/div[2]/div/div/table/tbody"
					+ "//button[normalize-space(.)='" + dayOfMonth
						+ "' and not(@disabled)]")
				.click();
	}

	public void selectDateInCalendar2() {
		int dayOfMonth = LocalDate.now().plusDays(1).getDayOfMonth();
		page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[2]/div/div/table/tbody"
				+ "//button[@name='day' and normalize-space(.)='" + dayOfMonth + "' and not(@disabled)]")
				.first()
				.click();
	}
}
