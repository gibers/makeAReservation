package com.hackpicktable.makeAReservation.impl.soloitem;

import org.springframework.stereotype.Component;

import com.hackpicktable.makeAReservation.utils.GetXPathFromText;
import com.microsoft.playwright.Page;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class SelectZoneSouhaiteItem {

	private final Page page;
	private final String ZONE_SOUHAITE_TEXT = "Menu du Jour";

	public void selectZoneSouhaite() {
		String xpath = GetXPathFromText.getXPathFromText(page, ZONE_SOUHAITE_TEXT);
		page.locator("xpath=" + xpath).click();
	}

}
