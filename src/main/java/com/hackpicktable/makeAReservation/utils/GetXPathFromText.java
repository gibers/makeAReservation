package com.hackpicktable.makeAReservation.utils;

import com.microsoft.playwright.Page;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GetXPathFromText {

	public static String getTruncatedXPath(Page page, String text) {
		String xpath = GetXPathFromText.getXPathFromText(page, text);
		var matcher = java.util.regex.Pattern.compile("^(.*/form(?:\\[\\d+\\])?/[^/]+)(?:/.*)?$").matcher(xpath);
		if (!matcher.matches()) {
			throw new IllegalStateException("Element title is not inside a form child: " + text);
		}
		return matcher.group(1);
	}

	public static String getXPathFromText(Page page, String text) {
		String xpath = (String) page.locator("form").getByText(text).first().evaluate("""
				element => {
				  const segments = [];
				  for (let node = element; node && node.nodeType === Node.ELEMENT_NODE; node = node.parentElement) {
				    const siblings = node.parentElement
				      ? Array.from(node.parentElement.children).filter(sibling => sibling.tagName === node.tagName)
				      : [node];
				    const index = siblings.length > 1 ? `[${siblings.indexOf(node) + 1}]` : '';
				    segments.unshift(node.tagName.toLowerCase() + index);
				  }
				  return '/' + segments.join('/');
				}
				""");
		log.debug("XPath for element title '{}': {}", text, xpath);
		return xpath;
	}

}
