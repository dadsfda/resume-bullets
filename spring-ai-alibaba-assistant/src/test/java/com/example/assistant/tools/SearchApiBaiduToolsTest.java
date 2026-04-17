package com.example.assistant.tools;

import com.example.assistant.config.SearchApiProperties;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchApiBaiduToolsTest {

	@Test
	void searchWebFormatsAnswerBoxAndOrganicResults() {
		SearchApiProperties properties = new SearchApiProperties();
		properties.setDefaultPage(1);
		properties.setDefaultNum(10);

		SearchApiBaiduTools tools = new SearchApiBaiduTools(properties, request -> Map.of(
			"search_parameters", Map.of(
				"q", "OpenAI",
				"page", 2,
				"num", 5
			),
			"answer_box", Map.of(
				"title", "OpenAI",
				"answer", "AI research and product company"
			),
			"organic_results", List.of(
				Map.of(
					"position", 1,
					"title", "OpenAI Official Site",
					"link", "https://openai.com",
					"snippet", "Official website for OpenAI."
				),
				Map.of(
					"position", 2,
					"title", "OpenAI News",
					"link", "https://openai.com/news",
					"snippet", "Latest announcements."
				)
			)
		));

		String result = tools.searchWeb("OpenAI", 2, 5, null, null);

		assertTrue(result.contains("Query: OpenAI"));
		assertTrue(result.contains("Page: 2"));
		assertTrue(result.contains("Number of results requested: 5"));
		assertTrue(result.contains("Answer Box:"));
		assertTrue(result.contains("title: OpenAI"));
		assertTrue(result.contains("answer: AI research and product company"));
		assertTrue(result.contains("Organic Results:"));
		assertTrue(result.contains("1. OpenAI Official Site"));
		assertTrue(result.contains("2. OpenAI News"));
	}

	@Test
	void searchWebRejectsBlankQuery() {
		SearchApiProperties properties = new SearchApiProperties();
		properties.setDefaultPage(1);
		properties.setDefaultNum(10);
		SearchApiBaiduTools tools = new SearchApiBaiduTools(properties, request -> Map.of());

		assertThrows(IllegalArgumentException.class, () -> tools.searchWeb("   ", 1, 10, null, null));
	}
}
