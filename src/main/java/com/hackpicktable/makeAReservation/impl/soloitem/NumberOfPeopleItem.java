package com.hackpicktable.makeAReservation.impl.soloitem;

import java.util.List;

import org.springframework.stereotype.Component;

import com.microsoft.playwright.Page;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class NumberOfPeopleItem {

	private final Page page;
	final List<Integer> listCapacityOrder = List.of(4, 3, 5, 2, 6, 1, 7); // 7 items

	public void selectNumberOfPeople1() {
		var dropdownButton = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[4]/div[1]/div/button");
		dropdownButton.click();
		var select = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[4]/div[1]/div/select");
		select.waitFor();
		boolean optionSelected = false;
		for (Integer capacity : listCapacityOrder) {
			var option = select.locator("xpath=./option[@value='" + capacity + "']");
			if (option.count() > 0 && option.isEnabled()) {
				select.selectOption(Integer.toString(capacity));
				page.mouse().click(5, 5);
				optionSelected = true;
				break;
			}
		}
		if (!optionSelected) {
			throw new IllegalStateException("No available party size found in the select element.");
		}
	}

	public void selectNumberOfPeople2() {
		for (Integer capacity : listCapacityOrder) {
			var button = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[3]/div[1]/div/div/button[normalize-space(.)='"
					+ capacity + "']");
			if (button.count() > 0 && button.isEnabled()) {
				button.first().click();
				return;
			}
		}
		throw new IllegalStateException("No available party-size button found in the expected order.");
	}

	public void selectNumberOfPeople3() {
		for (Integer capacity : listCapacityOrder) {
			var button = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[2]/div[1]/div/button[normalize-space(.)='"
					+ capacity + "']");
			if (button.count() > 0 && button.isEnabled()) {
				button.first().click();
				return;
			}
		}
		throw new IllegalStateException("No available party-size button found in the expected order.");
	}

	public void selectNumberOfPeople4() {
		for (Integer capacity : listCapacityOrder) {
			var button = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[2]/div[2]/div/button[normalize-space(.)='"
					+ capacity + "']");
			if (button.count() > 0 && button.isEnabled()) {
				button.first().click();
				return;
			}
		}
		throw new IllegalStateException("No available party-size button found in the expected order.");
	}

	public void selectNumberOfPeople5() {
		for (Integer capacity : listCapacityOrder) {
			var button = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[2]/div[3]/div/button["
					+ capacity + "]");
			if (button.count() > 0 && button.isEnabled()) {
				button.first().click();
				return;
			}
		}
		throw new IllegalStateException("No available party-size button found in the expected order.");
	}

	public void selectNumberOfPeople6() {
		for (Integer capacity : listCapacityOrder) {
			var button = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[4]/div[1]/div/div/button["
					+ capacity + "]");
			if (button.count() > 0 && button.isEnabled()) {
				button.first().click();
				return;
			}
		}
		throw new IllegalStateException("No available party-size button found in the expected order.");
	}

	public void selectNumberOfPeople7() {
		for (Integer capacity : listCapacityOrder) {
			var button = page.locator("xpath=/html/body/div/div[2]/div/div[2]/form/div[5]/div[1]/div/div/button["
					+ capacity + "]");
			if (button.count() > 0 && button.isEnabled()) {
				button.first().click();
				return;
			}
		}
		throw new IllegalStateException("No available party-size button found in the expected order.");
	}

}
