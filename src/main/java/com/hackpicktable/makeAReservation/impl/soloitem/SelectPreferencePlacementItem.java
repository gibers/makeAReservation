package com.hackpicktable.makeAReservation.impl.soloitem;

import org.springframework.stereotype.Component;

import com.hackpicktable.makeAReservation.utils.GetXPathFromText;
import com.microsoft.playwright.Page;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@AllArgsConstructor
@Slf4j
public class SelectPreferencePlacementItem {

	private final Page page;
	private final String ITEM_TITLE = "Préférence de placement";

	public void selectPreferencePlacement() {
		this.computeXPathFromElementTitle();
	}

	private void computeXPathFromElementTitle() {
		String truncatedXPath = GetXPathFromText.getTruncatedXPath(page, ITEM_TITLE);
		log.debug("Truncated XPath: {}", truncatedXPath);
		String finalXPath = truncatedXPath + "/div[1]/div/div[2]/label[1]/span";
		log.debug("Final XPath: {}", finalXPath);
		page.locator("xpath=" + finalXPath).click();
	}

}
