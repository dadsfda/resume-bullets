package com.example.assistant.tools;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebFetchToolsTest {

	@Test
	void fetchWebPageFormatsTitleUrlAndContent() throws IOException {
		WebFetchTools tools = new WebFetchTools(url -> """
			<html>
			  <head>
			    <title>Example Domain</title>
			    <link rel="canonical" href="https://example.com/final" />
			  </head>
			  <body>
			    <main>
			      <h1>Example Domain</h1>
			      <p>This domain is for use in illustrative examples in documents.</p>
			    </main>
			  </body>
			</html>
			""");

		String result = tools.fetchWebPage("https://example.com");

		assertTrue(result.contains("Title: Example Domain"));
		assertTrue(result.contains("URL: https://example.com/final"));
		assertTrue(result.contains("Content:"));
		assertTrue(result.contains("This domain is for use in illustrative examples in documents."));
	}

	@Test
	void fetchWebPageRejectsBlankUrl() {
		WebFetchTools tools = new WebFetchTools(url -> "");

		assertThrows(IllegalArgumentException.class, () -> tools.fetchWebPage("   "));
	}

	@Test
	void fetchWebPageRejectsNonHttpUrls() {
		WebFetchTools tools = new WebFetchTools(url -> "");

		assertThrows(IllegalArgumentException.class, () -> tools.fetchWebPage("file:///tmp/test.html"));
	}
}
