package com.example.assistant.tools;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AssistantToolRegistryTest {

	@Test
	void getAllToolCallbacksRegistersAllTools() {
		DateTimeTools dateTimeTools = new DateTimeTools();
		AssistantToolRegistry registry = new AssistantToolRegistry(
			dateTimeTools,
			new SearchApiBaiduTools(null, request -> java.util.Map.of()),
			new WebFetchTools(url -> ""),
			new PdfGenerateTools(java.nio.file.Path.of("generated/pdfs"), (html, outputPath) -> outputPath)
		);

		ToolCallback[] callbacks = registry.getToolCallbacks();

		assertNotNull(callbacks);
		assertEquals(4, callbacks.length);
	}
}
