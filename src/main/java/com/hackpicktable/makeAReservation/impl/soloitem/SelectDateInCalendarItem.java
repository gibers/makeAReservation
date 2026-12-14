package com.hackpicktable.makeAReservation.impl.soloitem;

import java.time.LocalDate;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.hackpicktable.makeAReservation.utils.GetXPathFromText;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
@Slf4j
public class SelectDateInCalendarItem {

	private final Page page;
	private final String ITEM_TITLE = "Choisissez une date";
	@Getter
	private LocalDate dateReservation;

	public void selectDateInCalendar1() {
		String xpathRef = "/html/body/div/div[2]/div/div[2]/form/div[2]/div[2]/div/div/table/tbody";
		page.locator("xpath=" + xpathRef)
				.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(1000));
		commonLogic(xpathRef);
	}

	// ----------------------------------------------------

	/** TODO: en cas de plantage, utiliser {@link #selectDateInCalendar3()}. */
	public void selectDateInCalendar2() {
		String xpathRef = "/html/body/div/div[2]/div/div[2]/form/div[3]/div[2]/div/div/table/tbody";
		commonLogic(xpathRef);
	}

	public void selectDateInCalendar3() {
		final String xpathRef = computeXPathFromElementTitle("/div[2]/div/div/table/tbody");
		commonLogic(xpathRef);
	}

	private String computeXPathFromElementTitle(String suffixe) {
		String truncatedXPath = GetXPathFromText.getTruncatedXPath(page, ITEM_TITLE);
		log.debug("Truncated XPath: {}", truncatedXPath);
		String finalXPath = truncatedXPath + suffixe;
		log.debug("Final XPath: {}", finalXPath);
		return finalXPath;
	}


	// ----------------------------------------------------

	private void commonLogic(String xpathRef) {
		LocalDate dateToSearch = LocalDate.now().plusDays(1);
		int dayOfMonth = dateToSearch.getDayOfMonth();
		Locator availableDayButton = null;
		// if dateToSearch.getDayOfMonth() == 1, we need to go on next month before to look for available day
		if (dateToSearch.getDayOfMonth() != 1) {
			availableDayButton = getNextAvailableDayButton(xpathRef, dateToSearch);
			if (availableDayButton.count() == 0 && dayOfMonth < 25) {
				throw new RuntimeException("No reservation date found for this month");
			}
		}
		if (availableDayButton == null || availableDayButton.count() == 0) {
			availableDayButton = getAvailableDayOnNextMonth(xpathRef);
		}
		if (availableDayButton.count() > 0) {
			availableDayButton.click();
		} else {
			throw new RuntimeException("No reservation date found for the next month");
		}
	}

	private @NonNull Locator getAvailableDayOnNextMonth(String xpathRef) {
		clickOnNextMonthButton(xpathRef);
		LocalDate firstDayOfNextMonth = LocalDate.now().plusMonths(1).withDayOfMonth(1);
		return getNextAvailableDayButton(xpathRef, firstDayOfNextMonth);
	}

	private void clickOnNextMonthButton(String xpathRef) {
		Locator calendarBody = page.locator("xpath=" + xpathRef);
		Locator calendarTable = calendarBody.locator("xpath=..");
		Locator calendarDiv = calendarTable.locator("xpath=..");
		assert "DIV".equals(calendarDiv.evaluate("element => element.tagName"))
				: "Expected calendar container to be a div";
		Locator nextMonthButton = calendarDiv.locator("xpath=div/div[2]/button[2]");
		String nextMonthButtonXPath = xpathRef + "/../../div/div[2]/button[2]";
		log.debug("Next-month button XPath '{}': found {} matching element(s)",
				nextMonthButtonXPath,
				nextMonthButton.count());

		if (nextMonthButton.isDisabled()) {
			throw new IllegalStateException("tag next month not enabled");
		}
		nextMonthButton.click();
	}

	private @NonNull Locator getNextAvailableDayButton(String xpath, LocalDate startDateToSearch) {
		int lastDayOfMonth = startDateToSearch.lengthOfMonth();
		this.dateReservation = startDateToSearch;

		Locator availableDayButton;
		do {
			availableDayButton = page.locator("xpath=" + xpath + "//button[normalize-space(.)='" + dateReservation.getDayOfMonth()
					+ "' and not(@disabled) and not(contains(concat(' ', normalize-space(@class), ' '), ' day-outside '))]");
			if (availableDayButton.count() > 0 || dateReservation.getDayOfMonth() == lastDayOfMonth) {
				break;
			}
			dateReservation = dateReservation.plusDays(1);
		} while (dateReservation.getDayOfMonth() <= lastDayOfMonth);
		return availableDayButton;
	}
}
