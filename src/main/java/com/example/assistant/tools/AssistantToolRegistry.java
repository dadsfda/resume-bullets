package com.example.assistant.tools;

import org.jetbrains.annotations.NotNull;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

@Component
public class AssistantToolRegistry implements ToolCallbackProvider {

	private final ToolCallback[] allToolCallbacks;

	public AssistantToolRegistry(DateTimeTools dateTimeTools, SearchApiBaiduTools searchApiBaiduTools, WebFetchTools webFetchTools,
			PdfGenerateTools pdfGenerateTools) {
		this.allToolCallbacks = ToolCallbacks.from(
			dateTimeTools,
			searchApiBaiduTools,
			webFetchTools,
			pdfGenerateTools
		);
	}



	@NotNull
	@Override
	public ToolCallback[] getToolCallbacks() {
		return allToolCallbacks;
	}
}
